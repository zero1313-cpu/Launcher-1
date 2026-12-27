import { useEffect, useMemo, useState } from 'react';
import {
  Bell,
  ChevronRight,
  Cpu,
  Grid,
  History,
  Home,
  Info,
  Search,
  Settings,
  X,
} from 'lucide-react';
import {
  CUSTOM_ACCENT_SWATCHES,
  PREVIEW_APPS,
  THEME_PRESETS,
  filterAndSortApps,
  formatLauncherClock,
  formatLauncherDate,
  resolveThemePalette,
  type AppSortOrderId,
  type ClockFormatId,
  type FontFamilyId,
  type LauncherAppItem,
  type LauncherNotificationItem,
  type LauncherPreferences,
  type LauncherScreenId,
  type ThemePresetId,
  type WallpaperModeId,
} from '../utils/launcherLogic';

interface PhoneLauncherPreviewProps {
  preferences: LauncherPreferences;
  notifications: LauncherNotificationItem[];
  orientation: 'portrait' | 'landscape';
  showBoot: boolean;
  onFinishBoot: () => void;
  onUpdatePreferences: (updater: (prev: LauncherPreferences) => LauncherPreferences) => void;
  onResetPreferences: () => void;
  onLaunchApp: (app: LauncherAppItem) => void;
  onClearHistory: () => void;
  onDismissNotification: (key: string) => void;
  onRestoreNotifications: () => void;
  activeScreen: LauncherScreenId;
  onSelectScreen: (screen: LauncherScreenId) => void;
}

const BOOT_LINES = [
  'KARAL TERMINAL OS',
  'Initializing terminal surface and monospace fonts...',
  'Loading local DataStore preferences... OK',
  'Querying installed launchable applications... OK',
  'Binding non-root Android hardware metrics... OK',
  'Host ready: root@pixel-karal',
];

const NAV_ITEMS: Array<{
  id: LauncherScreenId;
  label: string;
  shortLabel: string;
  icon: typeof Home;
}> = [
  { id: 'home', label: 'Home', shortLabel: 'HOME', icon: Home },
  { id: 'apps', label: 'Applications', shortLabel: 'APPS', icon: Grid },
  { id: 'recents', label: 'Recent Apps', shortLabel: 'RECENT', icon: History },
  { id: 'device', label: 'Device Info', shortLabel: 'INFO', icon: Cpu },
  { id: 'notifications', label: 'Notifications', shortLabel: 'ALERTS', icon: Bell },
  { id: 'settings', label: 'Settings & Themes', shortLabel: 'THEME', icon: Settings },
  { id: 'about', label: 'About', shortLabel: 'ABOUT', icon: Info },
];

export function PhoneLauncherPreview({
  preferences,
  notifications,
  orientation,
  showBoot,
  onFinishBoot,
  onUpdatePreferences,
  onResetPreferences,
  onLaunchApp,
  onClearHistory,
  onDismissNotification,
  onRestoreNotifications,
  activeScreen,
  onSelectScreen,
}: PhoneLauncherPreviewProps) {
  const palette = useMemo(() => resolveThemePalette(preferences), [preferences]);
  const [now, setNow] = useState<Date>(() => new Date());
  const [bootLineCount, setBootLineCount] = useState(1);
  const [searchQuery, setSearchQuery] = useState('');
  const [sortOrder, setSortOrder] = useState<AppSortOrderId>('alpha');
  const [shortcutApp, setShortcutApp] = useState<LauncherAppItem | null>(null);
  const [launchingApp, setLaunchingApp] = useState<LauncherAppItem | null>(null);
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const [notifAccessGranted, setNotifAccessGranted] = useState(true);
  const [expandedNotifKey, setExpandedNotifKey] = useState<string | null>(null);
  const [greetingDraft, setGreetingDraft] = useState(preferences.bootGreeting);
  const [typedGreetingLen, setTypedGreetingLen] = useState(
    preferences.animationsEnabled ? 0 : preferences.bootGreeting.length
  );

  useEffect(() => {
    setGreetingDraft(preferences.bootGreeting);
  }, [preferences.bootGreeting]);

  // Live clock tick (1s)
  useEffect(() => {
    const timer = window.setInterval(() => setNow(new Date()), 1000);
    return () => window.clearInterval(timer);
  }, []);

  // Boot sequence animation
  useEffect(() => {
    if (!showBoot) return;
    if (!preferences.bootAnimationEnabled) {
      onFinishBoot();
      return;
    }
    setBootLineCount(1);
    const stepTimer = window.setInterval(() => {
      setBootLineCount((prev) => {
        if (prev >= BOOT_LINES.length) {
          window.clearInterval(stepTimer);
          return prev;
        }
        return prev + 1;
      });
    }, 180);

    const finishTimer = window.setTimeout(() => {
      onFinishBoot();
    }, 1550);

    return () => {
      window.clearInterval(stepTimer);
      window.clearTimeout(finishTimer);
    };
  }, [showBoot, preferences.bootAnimationEnabled, onFinishBoot]);

  // Typing-style display-only reveal for greeting
  useEffect(() => {
    if (!preferences.animationsEnabled) {
      setTypedGreetingLen(preferences.bootGreeting.length);
      return;
    }
    setTypedGreetingLen(0);
    const timer = window.setInterval(() => {
      setTypedGreetingLen((prev) => {
        if (prev >= preferences.bootGreeting.length) {
          window.clearInterval(timer);
          return prev;
        }
        return prev + 1;
      });
    }, 22);
    return () => window.clearInterval(timer);
  }, [preferences.bootGreeting, preferences.animationsEnabled, showBoot]);

  // Auto-dismiss transient launcher message
  useEffect(() => {
    if (!toastMessage) return;
    const t = window.setTimeout(() => setToastMessage(null), 2800);
    return () => window.clearTimeout(t);
  }, [toastMessage]);

  const filteredApps = useMemo(
    () => filterAndSortApps(PREVIEW_APPS, searchQuery, sortOrder, preferences.recentPackageHistory),
    [searchQuery, sortOrder, preferences.recentPackageHistory]
  );

  const recentApps = useMemo(() => {
    const byPkg = new Map(PREVIEW_APPS.map((a) => [a.packageName, a]));
    return preferences.recentPackageHistory
      .map((pkg) => byPkg.get(pkg))
      .filter((item): item is LauncherAppItem => Boolean(item));
  }, [preferences.recentPackageHistory]);

  const handleOpenApp = (app: LauncherAppItem) => {
    if (app.restricted) {
      setToastMessage(`Unable to launch ${app.label}: Activity is restricted by Android.`);
      return;
    }
    onLaunchApp(app);
    setShortcutApp(null);
    setLaunchingApp(app);
    window.setTimeout(() => setLaunchingApp(null), 850);
  };

  const wallpaperBg =
    preferences.wallpaperMode === 'grid'
      ? {
          backgroundImage: `linear-gradient(${palette.divider} 1px, transparent 1px), linear-gradient(90deg, ${palette.divider} 1px, transparent 1px)`,
          backgroundSize: '28px 28px',
        }
      : undefined;

  const isLandscape = orientation === 'landscape';

  const frameClass = isLandscape
    ? 'w-full max-w-[780px] h-[440px]'
    : 'w-full max-w-[392px] h-[720px]';

  return (
    <div
      className={`relative mx-auto rounded-[28px] border border-[#2A3138] bg-[#14171A] p-2.5 shadow-2xl shadow-black/50 transition-all duration-200 ${frameClass}`}
      data-testid="phone-launcher-frame"
      data-theme-preset={preferences.themePreset}
      data-active-screen={activeScreen}
    >
      {/* Inner Android screen */}
      <div
        className={`relative flex h-full w-full flex-col overflow-hidden rounded-[20px] border border-black/40 ${palette.fontClassName}`}
        style={{
          backgroundColor: palette.background,
          color: palette.textPrimary,
          fontSize: `${preferences.fontSizePx}px`,
          ...wallpaperBg,
        }}
      >
        {/* Optional wallpaper tint overlay */}
        <div
          className="pointer-events-none absolute inset-0"
          style={{
            backgroundColor: palette.background,
            opacity: preferences.wallpaperMode === 'grid' ? preferences.wallpaperOverlayAlpha : 1,
          }}
        />

        {/* Android status bar indicator (read-only system chrome) */}
        <div
          className="relative z-10 flex shrink-0 items-center justify-between px-4 py-2 text-[11px] tabular-nums"
          style={{ color: palette.textMuted, borderBottom: `1px solid ${palette.divider}` }}
        >
          <span>{formatLauncherClock(now, preferences.clockFormat).slice(0, 5)}</span>
          <span className="truncate px-2 text-[10px]">
            {showBoot ? 'BOOT' : NAV_ITEMS.find((n) => n.id === activeScreen)?.label}
          </span>
          <span className="whitespace-nowrap">Wi-Fi · 85%</span>
        </div>

        {/* Screen Body */}
        {showBoot ? (
          <button
            type="button"
            onClick={onFinishBoot}
            className="relative z-10 flex flex-1 flex-col items-start justify-between p-6 text-left focus-visible:outline-none focus-visible:ring-2"
            style={{ backgroundColor: palette.background }}
            aria-label="Skip terminal boot animation"
          >
            <div className="mt-10 space-y-2.5">
              {BOOT_LINES.slice(0, bootLineCount).map((line, idx) => (
                <p
                  key={line}
                  className={idx === 0 ? 'font-bold tracking-wider' : 'opacity-90'}
                  style={{
                    color: idx === 0 ? palette.accent : palette.textMuted,
                    fontSize: idx === 0 ? `${preferences.fontSizePx + 3}px` : `${preferences.fontSizePx - 1}px`,
                  }}
                >
                  {line}
                </p>
              ))}
              <div className="flex items-center gap-2 pt-2">
                <span style={{ color: palette.accent }}>&gt;</span>
                <span
                  className={`inline-block h-3.5 w-2 ${preferences.animationsEnabled ? 'karal-cursor' : ''}`}
                  style={{ backgroundColor: palette.accent }}
                />
              </div>
            </div>
            <p className="w-full text-center text-[11px]" style={{ color: palette.textMuted }}>
              Tap anywhere to skip
            </p>
          </button>
        ) : (
          <>
            <main
              className="karal-scroll relative z-10 flex-1 overflow-y-auto px-4 py-3"
              key={activeScreen}
            >
              <div className={preferences.animationsEnabled ? 'karal-enter' : ''}>
                {activeScreen === 'home' && (
                  <div className="space-y-4">
                    {/* Hostname & live clock */}
                    <section>
                      <div className="flex items-center gap-2">
                        <span
                          className="font-bold tracking-tight"
                          style={{ color: palette.accent, fontSize: `${preferences.fontSizePx + 1}px` }}
                        >
                          root@karal-device
                        </span>
                        <span
                          className={`inline-block h-3.5 w-2 ${preferences.animationsEnabled ? 'karal-cursor' : ''}`}
                          style={{ backgroundColor: palette.accent }}
                          aria-hidden="true"
                        />
                      </div>
                      <p
                        className="mt-1 font-semibold tabular-nums"
                        style={{
                          color: palette.textPrimary,
                          fontSize: `${preferences.fontSizePx + 3}px`,
                        }}
                        data-testid="launcher-clock"
                      >
                        {formatLauncherClock(now, preferences.clockFormat)}
                      </p>
                      <p className="text-[11px]" style={{ color: palette.textMuted }}>
                        {formatLauncherDate(now)}
                      </p>
                      <p
                        className="mt-2 leading-relaxed"
                        style={{ color: palette.textMuted, fontSize: `${preferences.fontSizePx - 1}px` }}
                      >
                        {preferences.bootGreeting.slice(0, typedGreetingLen)}
                      </p>
                    </section>

                    {/* System Information Block */}
                    {preferences.showSystemInfo && (
                      <section>
                        <TerminalSectionTitle
                          title="System Information"
                          trailing="Details >"
                          accent={palette.accent}
                          muted={palette.textMuted}
                          divider={palette.divider}
                          onAction={() => onSelectScreen('device')}
                        />
                        <div className="mt-2 space-y-1 text-[12px] tabular-nums">
                          <InfoLine label="DEVICE" value="Android Smartphone" muted={palette.textMuted} text={palette.textPrimary} />
                          <InfoLine label="OS" value="Android 16 (API 36)" muted={palette.textMuted} text={palette.textPrimary} />
                          <InfoLine label="BATTERY" value="85% (Charging)" muted={palette.textMuted} text={palette.textPrimary} />
                          <InfoLine label="NETWORK" value="Connected (Wi-Fi)" muted={palette.textMuted} text={palette.textPrimary} />
                          <InfoLine label="STORAGE" value="68.4 GB free / 128 GB" muted={palette.textMuted} text={palette.textPrimary} />
                          <InfoLine label="RAM" value="4.2 GB free / 8.0 GB" muted={palette.textMuted} text={palette.textPrimary} />
                          <InfoLine label="CPU ARCH" value="aarch64 (arm64-v8a)" muted={palette.textMuted} text={palette.textPrimary} />
                          <InfoLine
                            label="ALERTS"
                            value={`${notifications.length} active`}
                            muted={palette.textMuted}
                            text={palette.textPrimary}
                          />
                        </div>
                      </section>
                    )}

                    {/* Recently used */}
                    {recentApps.length > 0 && (
                      <section>
                        <TerminalSectionTitle
                          title="Recently Used"
                          trailing={`${Math.min(3, recentApps.length)} apps`}
                          accent={palette.accent}
                          muted={palette.textMuted}
                          divider={palette.divider}
                          onAction={() => onSelectScreen('recents')}
                        />
                        <div className="mt-1">
                          {recentApps.slice(0, 3).map((app, i) => (
                            <TerminalAppRow
                              key={`recent-${app.id}`}
                              index={i + 1}
                              app={app}
                              palette={palette}
                              onClick={() => handleOpenApp(app)}
                            />
                          ))}
                        </div>
                      </section>
                    )}

                    {/* Indexed Applications */}
                    <section>
                      <TerminalSectionTitle
                        title="Applications"
                        trailing={`${PREVIEW_APPS.length} total`}
                        accent={palette.accent}
                        muted={palette.textMuted}
                        divider={palette.divider}
                        onAction={() => onSelectScreen('apps')}
                      />
                      <div className="mt-1">
                        {PREVIEW_APPS.slice(0, 7).map((app, i) => (
                          <TerminalAppRow
                            key={app.id}
                            index={i + 1}
                            app={app}
                            palette={palette}
                            onClick={() => handleOpenApp(app)}
                          />
                        ))}
                      </div>
                    </section>

                    <div className="grid grid-cols-2 gap-2 pt-1 pb-2">
                      <button
                        type="button"
                        onClick={() => onSelectScreen('apps')}
                        className="min-h-[44px] rounded border px-3 py-2 text-[12px] font-semibold transition-opacity hover:opacity-90 focus-visible:outline-none focus-visible:ring-2"
                        style={{
                          backgroundColor: palette.accent,
                          borderColor: palette.accent,
                          color: palette.onAccent,
                        }}
                      >
                        All Apps ({PREVIEW_APPS.length})
                      </button>
                      <button
                        type="button"
                        onClick={() => onSelectScreen('settings')}
                        className="min-h-[44px] rounded border px-3 py-2 text-[12px] font-semibold transition-colors focus-visible:outline-none focus-visible:ring-2"
                        style={{
                          backgroundColor: palette.surface,
                          borderColor: palette.divider,
                          color: palette.accent,
                        }}
                      >
                        Themes
                      </button>
                    </div>
                  </div>
                )}

                {activeScreen === 'apps' && (
                  <div className="space-y-3">
                    <TerminalSectionTitle
                      title="Application Directory"
                      trailing={`${filteredApps.length} shown`}
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="flex items-center gap-2">
                      <div
                        className="flex flex-1 items-center gap-2 rounded border px-2.5"
                        style={{
                          backgroundColor: palette.surface,
                          borderColor: palette.divider,
                        }}
                      >
                        <Search className="h-3.5 w-3.5 shrink-0" style={{ color: palette.textMuted }} />
                        <input
                          type="text"
                          value={searchQuery}
                          onChange={(e) => setSearchQuery(e.target.value)}
                          placeholder="Search installed apps..."
                          aria-label="Search installed applications"
                          className="min-h-[42px] w-full bg-transparent text-[12px] outline-none placeholder:opacity-60"
                          style={{ color: palette.textPrimary }}
                        />
                        {searchQuery && (
                          <button
                            type="button"
                            onClick={() => setSearchQuery('')}
                            aria-label="Clear app search"
                            className="p-1"
                            style={{ color: palette.textMuted }}
                          >
                            <X className="h-3.5 w-3.5" />
                          </button>
                        )}
                      </div>
                      <button
                        type="button"
                        onClick={() => setSortOrder((prev) => (prev === 'alpha' ? 'recent' : 'alpha'))}
                        className="min-h-[42px] shrink-0 rounded border px-2.5 text-[11px] font-semibold whitespace-nowrap"
                        style={{
                          backgroundColor: palette.surface,
                          borderColor: palette.divider,
                          color: palette.accent,
                        }}
                      >
                        {sortOrder === 'alpha' ? 'A-Z' : 'Recent'}
                      </button>
                    </div>

                    {shortcutApp && (
                      <div
                        className="rounded border p-3 space-y-2"
                        style={{
                          backgroundColor: palette.surfaceElevated,
                          borderColor: palette.accent,
                        }}
                        role="region"
                        aria-label={`${shortcutApp.label} shortcuts`}
                      >
                        <div className="flex items-center justify-between gap-2">
                          <span className="truncate font-semibold" style={{ color: palette.accent }}>
                            {shortcutApp.label} Shortcuts
                          </span>
                          <button
                            type="button"
                            onClick={() => setShortcutApp(null)}
                            aria-label="Close app shortcuts"
                            className="rounded border px-2 py-1 text-[11px]"
                            style={{ borderColor: palette.divider, color: palette.textMuted }}
                          >
                            Close
                          </button>
                        </div>
                        {shortcutApp.shortcuts.length > 0 ? (
                          <div className="grid gap-1.5">
                            {shortcutApp.shortcuts.map((shortcut) => (
                              <button
                                key={shortcut}
                                type="button"
                                onClick={() => {
                                  setToastMessage(`Launching shortcut: ${shortcutApp.label} → ${shortcut}`);
                                  handleOpenApp(shortcutApp);
                                }}
                                className="min-h-[38px] w-full rounded border px-3 text-left text-[12px]"
                                style={{
                                  backgroundColor: palette.surface,
                                  borderColor: palette.divider,
                                  color: palette.textPrimary,
                                }}
                              >
                                {shortcut}
                              </button>
                            ))}
                          </div>
                        ) : (
                          <p className="text-[11px]" style={{ color: palette.textMuted }}>
                            No shortcuts exposed by this app.
                          </p>
                        )}
                      </div>
                    )}

                    {filteredApps.length === 0 ? (
                      <div className="py-10 text-center space-y-2">
                        <p className="text-[12px]" style={{ color: palette.textMuted }}>
                          No apps match "{searchQuery}".
                        </p>
                        <button
                          type="button"
                          onClick={() => setSearchQuery('')}
                          className="min-h-[40px] rounded border px-3 text-[12px] font-semibold"
                          style={{ borderColor: palette.divider, color: palette.accent }}
                        >
                          Clear Filter
                        </button>
                      </div>
                    ) : (
                      <div>
                        {filteredApps.map((app, idx) => (
                          <div
                            key={app.id}
                            className="flex items-center gap-2 py-2"
                            style={{ borderBottom: `1px solid ${palette.divider}` }}
                          >
                            <button
                              type="button"
                              onClick={() => handleOpenApp(app)}
                              className="flex min-h-[40px] flex-1 items-center gap-2.5 text-left"
                            >
                              <span
                                className="w-8 shrink-0 text-[11px] tabular-nums"
                                style={{ color: palette.textMuted }}
                              >
                                [{String(idx + 1).padStart(2, '0')}]
                              </span>
                              <span
                                className="flex h-6 w-6 shrink-0 items-center justify-center rounded border text-[10px] font-bold"
                                style={{
                                  borderColor: palette.divider,
                                  backgroundColor: palette.accentSoft,
                                  color: palette.accent,
                                }}
                                aria-hidden="true"
                              >
                                {app.iconGlyph}
                              </span>
                              <span className="min-w-0 flex-1">
                                <span className="block truncate font-medium" style={{ color: palette.textPrimary }}>
                                  {app.label}
                                </span>
                                <span
                                  className="block truncate text-[10px]"
                                  style={{ color: palette.textMuted }}
                                >
                                  {app.packageName}
                                </span>
                              </span>
                            </button>
                            <button
                              type="button"
                              onClick={() => setShortcutApp(app)}
                              aria-label={`Shortcuts for ${app.label}`}
                              className="min-h-[38px] shrink-0 rounded border px-2 text-[10px] font-semibold"
                              style={{
                                borderColor: palette.divider,
                                color: palette.accent,
                                backgroundColor: palette.surface,
                              }}
                            >
                              More
                            </button>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                )}

                {activeScreen === 'recents' && (
                  <div className="space-y-3">
                    <TerminalSectionTitle
                      title="Recent Applications"
                      trailing={`${recentApps.length} tracked`}
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    {recentApps.length === 0 ? (
                      <div className="py-12 text-center space-y-3">
                        <p className="text-[12px]" style={{ color: palette.textMuted }}>
                          No apps launched from this session yet.
                        </p>
                        <button
                          type="button"
                          onClick={() => onSelectScreen('apps')}
                          className="min-h-[42px] rounded border px-4 text-[12px] font-semibold"
                          style={{
                            backgroundColor: palette.accent,
                            borderColor: palette.accent,
                            color: palette.onAccent,
                          }}
                        >
                          Browse Applications
                        </button>
                      </div>
                    ) : (
                      <>
                        <div className="flex items-center justify-between text-[11px]">
                          <span style={{ color: palette.textMuted }}>Stored locally</span>
                          <button
                            type="button"
                            onClick={onClearHistory}
                            className="rounded border px-2.5 py-1.5 font-semibold"
                            style={{ borderColor: palette.divider, color: palette.accent }}
                          >
                            Clear History
                          </button>
                        </div>
                        <div>
                          {recentApps.map((app, i) => (
                            <div
                              key={`hist-${app.id}`}
                              className="flex items-center gap-2 py-2.5"
                              style={{ borderBottom: `1px solid ${palette.divider}` }}
                            >
                              <button
                                type="button"
                                onClick={() => handleOpenApp(app)}
                                className="flex min-h-[40px] w-full items-center gap-2.5 text-left"
                              >
                                <span className="w-8 shrink-0 text-[11px] tabular-nums" style={{ color: palette.textMuted }}>
                                  [{String(i + 1).padStart(2, '0')}]
                                </span>
                                <span className="min-w-0 flex-1">
                                  <span className="block truncate font-medium" style={{ color: palette.textPrimary }}>
                                    {app.label}
                                  </span>
                                  <span className="block text-[10px] tabular-nums" style={{ color: palette.textMuted }}>
                                    Launches: {preferences.launchCounts[app.packageName] ?? 1}
                                  </span>
                                </span>
                                <span className="text-[11px] font-bold" style={{ color: palette.accent }}>
                                  OPEN &gt;
                                </span>
                              </button>
                            </div>
                          ))}
                        </div>
                      </>
                    )}
                  </div>
                )}

                {activeScreen === 'device' && (
                  <div className="space-y-4">
                    <TerminalSectionTitle
                      title="Identity & OS"
                      trailing="No root"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="space-y-1 text-[12px] tabular-nums">
                      <InfoLine label="HOSTNAME" value="root@pixel-karal" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="VENDOR" value="Google" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="MODEL" value="Pixel 9 Pro (Preview)" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="ANDROID" value="16" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="API LEVEL" value="36" muted={palette.textMuted} text={palette.textPrimary} />
                    </div>

                    <TerminalSectionTitle
                      title="Power & Connectivity"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="space-y-1 text-[12px] tabular-nums">
                      <InfoLine label="BATTERY" value="85% (Charging)" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="TEMP" value="31.4 C" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="NETWORK" value="Connected" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="TRANSPORT" value="Wi-Fi 6E" muted={palette.textMuted} text={palette.textPrimary} />
                    </div>

                    <TerminalSectionTitle
                      title="Storage, Memory & CPU"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="space-y-1 text-[12px] tabular-nums">
                      <InfoLine label="STORAGE" value="68.4 GB free / 128 GB (47%)" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="RAM" value="4.2 GB free / 8.0 GB (48%)" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="DISPLAY" value="1080 x 2400 @ 420 dpi" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="CPU ARCH" value="aarch64" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="ABIS" value="arm64-v8a" muted={palette.textMuted} text={palette.textPrimary} />
                    </div>

                    <TerminalSectionTitle
                      title="Android System Settings"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="grid grid-cols-2 gap-2">
                      {['Wi-Fi', 'Display', 'Battery', 'Storage'].map((label) => (
                        <button
                          key={label}
                          type="button"
                          onClick={() => setToastMessage(`On device, opens Android ${label} settings.`)}
                          className="min-h-[42px] rounded border px-3 text-[12px] font-medium"
                          style={{
                            borderColor: palette.divider,
                            backgroundColor: palette.surface,
                            color: palette.accent,
                          }}
                        >
                          {label}
                        </button>
                      ))}
                    </div>
                  </div>
                )}

                {activeScreen === 'notifications' && (
                  <div className="space-y-3">
                    <TerminalSectionTitle
                      title="Notifications"
                      trailing={notifAccessGranted ? `${notifications.length} active` : 'Access off'}
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />

                    <div className="flex items-center justify-between gap-2 text-[11px]">
                      <span style={{ color: palette.textMuted }}>Notification Access</span>
                      <button
                        type="button"
                        onClick={() => setNotifAccessGranted((prev) => !prev)}
                        className="min-h-[36px] rounded border px-2.5 font-semibold"
                        style={{
                          borderColor: notifAccessGranted ? palette.accent : palette.divider,
                          backgroundColor: notifAccessGranted ? palette.accentSoft : palette.surface,
                          color: palette.accent,
                        }}
                      >
                        {notifAccessGranted ? 'Granted' : 'Disabled'}
                      </button>
                    </div>

                    {!notifAccessGranted ? (
                      <div
                        className="rounded border p-3.5 space-y-2.5"
                        style={{ borderColor: palette.divider, backgroundColor: palette.surface }}
                      >
                        <p className="font-semibold" style={{ color: palette.accent }}>
                          Notification Access Required
                        </p>
                        <p className="text-[11px] leading-relaxed" style={{ color: palette.textMuted }}>
                          Android requires explicit Notification Listener permission before a launcher can display notifications.
                        </p>
                        <button
                          type="button"
                          onClick={() => setNotifAccessGranted(true)}
                          className="min-h-[42px] w-full rounded border font-semibold"
                          style={{
                            backgroundColor: palette.accent,
                            borderColor: palette.accent,
                            color: palette.onAccent,
                          }}
                        >
                          Enable Notification Access
                        </button>
                      </div>
                    ) : notifications.length === 0 ? (
                      <div className="py-8 text-center space-y-2.5">
                        <p className="text-[12px]" style={{ color: palette.textMuted }}>
                          No active notifications.
                        </p>
                        <button
                          type="button"
                          onClick={onRestoreNotifications}
                          className="min-h-[38px] rounded border px-3 text-[11px] font-semibold"
                          style={{ borderColor: palette.divider, color: palette.accent }}
                        >
                          Restore Sample Alerts
                        </button>
                      </div>
                    ) : (
                      <div className="space-y-2">
                        {notifications.map((n) => {
                          const expanded = expandedNotifKey === n.key;
                          return (
                            <div
                              key={n.key}
                              className="rounded border p-3 space-y-1.5"
                              style={{ borderColor: palette.divider, backgroundColor: palette.surface }}
                            >
                              <button
                                type="button"
                                onClick={() => setExpandedNotifKey(expanded ? null : n.key)}
                                className="w-full text-left space-y-1"
                              >
                                <div className="flex items-center justify-between text-[10px]">
                                  <span className="font-bold uppercase" style={{ color: palette.accent }}>
                                    {n.appName}
                                  </span>
                                  <span className="tabular-nums" style={{ color: palette.textMuted }}>
                                    {n.timestampLabel}
                                  </span>
                                </div>
                                <p className="font-semibold" style={{ color: palette.textPrimary }}>
                                  {n.title}
                                </p>
                                <p
                                  className={`text-[11px] leading-relaxed ${expanded ? '' : 'line-clamp-2'}`}
                                  style={{ color: palette.textMuted }}
                                >
                                  {n.text}
                                </p>
                              </button>
                              {expanded && (
                                <div className="flex gap-2 pt-2">
                                  <button
                                    type="button"
                                    onClick={() => setToastMessage(`Opening ${n.appName} notification intent.`)}
                                    className="min-h-[38px] flex-1 rounded border font-semibold"
                                    style={{
                                      backgroundColor: palette.accent,
                                      borderColor: palette.accent,
                                      color: palette.onAccent,
                                    }}
                                  >
                                    Open
                                  </button>
                                  {n.isClearable && (
                                    <button
                                      type="button"
                                      onClick={() => onDismissNotification(n.key)}
                                      className="min-h-[38px] flex-1 rounded border font-semibold"
                                      style={{ borderColor: palette.divider, color: palette.accent }}
                                    >
                                      Dismiss
                                    </button>
                                  )}
                                </div>
                              )}
                            </div>
                          );
                        })}
                      </div>
                    )}

                    <div className="pt-2">
                      <TerminalSectionTitle
                        title="Android Platform Limits"
                        accent={palette.accent}
                        muted={palette.textMuted}
                        divider={palette.divider}
                      />
                      <p className="mt-2 text-[11px] leading-relaxed" style={{ color: palette.textMuted }}>
                        Third-party launchers cannot replace Android's system notification shade, lock screen, or protected status bar. Notifications are read locally via NotificationListenerService only when enabled.
                      </p>
                    </div>
                  </div>
                )}

                {activeScreen === 'settings' && (
                  <div className="space-y-4 pb-3">
                    <TerminalSectionTitle
                      title="Themes"
                      trailing="Local storage"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="space-y-1.5">
                      {THEME_PRESETS.map((preset) => {
                        const active = preferences.themePreset === preset.id;
                        return (
                          <button
                            key={preset.id}
                            type="button"
                            onClick={() =>
                              onUpdatePreferences((prev) => ({
                                ...prev,
                                themePreset: preset.id as ThemePresetId,
                              }))
                            }
                            aria-pressed={active}
                            className="flex min-h-[42px] w-full items-center justify-between rounded border px-3 text-left text-[12px]"
                            style={{
                              borderColor: active ? palette.accent : palette.divider,
                              backgroundColor: active ? palette.accentSoft : palette.surface,
                            }}
                          >
                            <span className="flex items-center gap-2.5">
                              <span
                                className="h-3.5 w-3.5 rounded-sm border border-white/20"
                                style={{ backgroundColor: preset.primaryHex }}
                              />
                              <span style={{ color: palette.textPrimary }}>{preset.name}</span>
                            </span>
                            <span
                              className="text-[10px] font-bold"
                              style={{ color: active ? palette.accent : palette.textMuted }}
                            >
                              {active ? 'ACTIVE' : 'SELECT'}
                            </span>
                          </button>
                        );
                      })}
                    </div>

                    <TerminalSectionTitle
                      title="Custom Accent"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="grid grid-cols-6 gap-2">
                      {CUSTOM_ACCENT_SWATCHES.map((hex) => {
                        const active =
                          preferences.themePreset === 'CUSTOM' &&
                          preferences.customAccentHex.toUpperCase() === hex;
                        return (
                          <button
                            key={hex}
                            type="button"
                            aria-label={`Set custom accent ${hex}`}
                            onClick={() =>
                              onUpdatePreferences((prev) => ({
                                ...prev,
                                themePreset: 'CUSTOM',
                                customAccentHex: hex,
                              }))
                            }
                            className="h-9 rounded border"
                            style={{
                              backgroundColor: hex,
                              borderColor: active ? palette.textPrimary : 'rgba(255,255,255,0.18)',
                              borderWidth: active ? '2px' : '1px',
                            }}
                          />
                        );
                      })}
                    </div>

                    <TerminalSectionTitle
                      title="Typography & Display"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="space-y-3">
                      <div>
                        <div className="mb-1 flex justify-between text-[11px] tabular-nums">
                          <label htmlFor="launcher-font-size" style={{ color: palette.textPrimary }}>
                            Font size
                          </label>
                          <span style={{ color: palette.textMuted }}>{preferences.fontSizePx}px</span>
                        </div>
                        <input
                          id="launcher-font-size"
                          type="range"
                          min={10}
                          max={16}
                          step={1}
                          value={preferences.fontSizePx}
                          onChange={(e) =>
                            onUpdatePreferences((prev) => ({
                              ...prev,
                              fontSizePx: Number(e.target.value),
                            }))
                          }
                          className="w-full accent-current"
                          style={{ accentColor: palette.accent }}
                        />
                      </div>

                      <div className="grid grid-cols-2 gap-1.5">
                        {(
                          [
                            ['jetbrains', 'JetBrains'],
                            ['ibm', 'IBM Plex'],
                            ['space', 'Space Mono'],
                            ['system', 'System'],
                          ] as Array<[FontFamilyId, string]>
                        ).map(([id, label]) => {
                          const active = preferences.fontFamily === id;
                          return (
                            <button
                              key={id}
                              type="button"
                              onClick={() =>
                                onUpdatePreferences((prev) => ({ ...prev, fontFamily: id }))
                              }
                              className="min-h-[38px] rounded border px-2 text-[11px] font-semibold"
                              style={{
                                backgroundColor: active ? palette.accent : palette.surface,
                                borderColor: active ? palette.accent : palette.divider,
                                color: active ? palette.onAccent : palette.accent,
                              }}
                            >
                              {label}
                            </button>
                          );
                        })}
                      </div>

                      <ToggleRow
                        label="Dark surface mode"
                        checked={preferences.isDarkMode}
                        palette={palette}
                        onToggle={() =>
                          onUpdatePreferences((prev) => ({ ...prev, isDarkMode: !prev.isDarkMode }))
                        }
                      />
                      <ToggleRow
                        label="Show system info on Home"
                        checked={preferences.showSystemInfo}
                        palette={palette}
                        onToggle={() =>
                          onUpdatePreferences((prev) => ({
                            ...prev,
                            showSystemInfo: !prev.showSystemInfo,
                          }))
                        }
                      />
                      <ToggleRow
                        label="Terminal animations"
                        checked={preferences.animationsEnabled}
                        palette={palette}
                        onToggle={() =>
                          onUpdatePreferences((prev) => ({
                            ...prev,
                            animationsEnabled: !prev.animationsEnabled,
                          }))
                        }
                      />
                    </div>

                    <TerminalSectionTitle
                      title="Clock & Wallpaper"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="grid grid-cols-2 gap-2">
                      {(['24h', '12h'] as ClockFormatId[]).map((fmt) => {
                        const active = preferences.clockFormat === fmt;
                        return (
                          <button
                            key={fmt}
                            type="button"
                            onClick={() =>
                              onUpdatePreferences((prev) => ({ ...prev, clockFormat: fmt }))
                            }
                            className="min-h-[38px] rounded border text-[11px] font-semibold"
                            style={{
                              backgroundColor: active ? palette.accent : palette.surface,
                              borderColor: active ? palette.accent : palette.divider,
                              color: active ? palette.onAccent : palette.accent,
                            }}
                          >
                            {fmt === '24h' ? '24-Hour Clock' : '12-Hour Clock'}
                          </button>
                        );
                      })}
                    </div>
                    <div className="grid grid-cols-2 gap-2">
                      {(
                        [
                          ['solid', 'Solid Terminal'],
                          ['grid', 'Subtle Grid'],
                        ] as Array<[WallpaperModeId, string]>
                      ).map(([mode, label]) => {
                        const active = preferences.wallpaperMode === mode;
                        return (
                          <button
                            key={mode}
                            type="button"
                            onClick={() =>
                              onUpdatePreferences((prev) => ({ ...prev, wallpaperMode: mode }))
                            }
                            className="min-h-[38px] rounded border text-[11px] font-semibold"
                            style={{
                              backgroundColor: active ? palette.accent : palette.surface,
                              borderColor: active ? palette.accent : palette.divider,
                              color: active ? palette.onAccent : palette.accent,
                            }}
                          >
                            {label}
                          </button>
                        );
                      })}
                    </div>

                    <TerminalSectionTitle
                      title="Boot Greeting"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="flex gap-2">
                      <input
                        type="text"
                        value={greetingDraft}
                        onChange={(e) => setGreetingDraft(e.target.value.slice(0, 120))}
                        aria-label="Custom boot greeting"
                        className="min-h-[40px] flex-1 rounded border px-2.5 text-[11px] outline-none"
                        style={{
                          backgroundColor: palette.surface,
                          borderColor: palette.divider,
                          color: palette.textPrimary,
                        }}
                      />
                      <button
                        type="button"
                        onClick={() => {
                          onUpdatePreferences((prev) => ({ ...prev, bootGreeting: greetingDraft }));
                          setToastMessage('Boot greeting saved locally.');
                        }}
                        className="min-h-[40px] shrink-0 rounded border px-3 text-[11px] font-semibold"
                        style={{
                          backgroundColor: palette.accent,
                          borderColor: palette.accent,
                          color: palette.onAccent,
                        }}
                      >
                        Save
                      </button>
                    </div>

                    <button
                      type="button"
                      onClick={() => {
                        onResetPreferences();
                        setToastMessage('Default launcher settings restored.');
                      }}
                      className="min-h-[42px] w-full rounded border text-[11px] font-semibold"
                      style={{
                        borderColor: palette.divider,
                        backgroundColor: palette.surface,
                        color: palette.accent,
                      }}
                    >
                      Reset Defaults
                    </button>
                  </div>
                )}

                {activeScreen === 'about' && (
                  <div className="space-y-4">
                    <div>
                      <h2
                        className="font-bold tracking-tight"
                        style={{ color: palette.accent, fontSize: `${preferences.fontSizePx + 4}px` }}
                      >
                        KARAL TERMINAL OS
                      </h2>
                      <p
                        className="mt-1.5 text-[12px] leading-relaxed"
                        style={{ color: palette.textMuted }}
                      >
                        Touch-first Android Home Launcher using a clean Linux terminal visual design language. Zero command typing, zero root access, and 100% offline operation.
                      </p>
                    </div>
                    <TerminalSectionTitle
                      title="Specifications"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <div className="space-y-1 text-[12px]">
                      <InfoLine label="STACK" value="Kotlin + Jetpack Compose" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="TARGET" value="Android 16 (API 36)" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="MIN SDK" value="Android 8.0 (API 26)" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="STORAGE" value="DataStore Preferences" muted={palette.textMuted} text={palette.textPrimary} />
                      <InfoLine label="NETWORK" value="Offline only" muted={palette.textMuted} text={palette.textPrimary} />
                    </div>
                    <TerminalSectionTitle
                      title="Privacy"
                      accent={palette.accent}
                      muted={palette.textMuted}
                      divider={palette.divider}
                    />
                    <p className="text-[11px] leading-relaxed" style={{ color: palette.textMuted }}>
                      No Firebase, no analytics SDK, no accounts, and no cloud API calls. Settings and launch history stay exclusively on the device.
                    </p>
                  </div>
                )}
              </div>
            </main>

            {/* App launch transition overlay */}
            {launchingApp && (
              <div
                className="karal-launch-overlay absolute inset-0 z-30 flex flex-col items-center justify-center p-6 text-center"
                style={{ backgroundColor: palette.background }}
                role="status"
                aria-live="polite"
              >
                <div
                  className="mb-3 flex h-14 w-14 items-center justify-center rounded-lg border text-lg font-bold"
                  style={{
                    borderColor: palette.accent,
                    backgroundColor: palette.accentSoft,
                    color: palette.accent,
                  }}
                >
                  {launchingApp.iconGlyph}
                </div>
                <p className="font-bold" style={{ color: palette.accent }}>
                  Opening {launchingApp.label}
                </p>
                <p className="mt-1 text-[11px]" style={{ color: palette.textMuted }}>
                  {launchingApp.packageName}
                </p>
              </div>
            )}

            {/* Toast feedback */}
            {toastMessage && (
              <div
                className="relative z-20 mx-3 mb-2 rounded border px-3 py-2 text-[11px]"
                style={{
                  borderColor: palette.accent,
                  backgroundColor: palette.surfaceElevated,
                  color: palette.accent,
                }}
                role="status"
              >
                {toastMessage}
              </div>
            )}

            {/* Bottom touch navigation bar */}
            <nav
              className="karal-scroll relative z-10 flex shrink-0 items-center justify-between gap-1 overflow-x-auto px-2 py-2"
              style={{
                backgroundColor: palette.surface,
                borderTop: `1px solid ${palette.divider}`,
              }}
              aria-label="Launcher screens"
            >
              {NAV_ITEMS.map((item) => {
                const selected = activeScreen === item.id;
                const badge = item.id === 'notifications' && notifications.length > 0;
                return (
                  <button
                    key={item.id}
                    type="button"
                    onClick={() => onSelectScreen(item.id)}
                    aria-current={selected ? 'page' : undefined}
                    className="min-h-[38px] shrink-0 rounded border px-1.5 text-[9.5px] font-semibold tracking-tight whitespace-nowrap transition-colors"
                    style={{
                      borderColor: selected ? palette.accent : 'transparent',
                      backgroundColor: selected ? palette.accentSoft : 'transparent',
                      color: selected ? palette.accent : palette.textMuted,
                    }}
                  >
                    {item.shortLabel}
                    {badge ? `·${notifications.length}` : ''}
                  </button>
                );
              })}
            </nav>
          </>
        )}
      </div>
    </div>
  );
}

function TerminalSectionTitle({
  title,
  trailing,
  accent,
  muted,
  divider,
  onAction,
}: {
  title: string;
  trailing?: string;
  accent: string;
  muted: string;
  divider: string;
  onAction?: () => void;
}) {
  return (
    <div style={{ borderBottom: `1px solid ${divider}` }} className="pb-1.5">
      <div className="flex items-center justify-between gap-2">
        <h3 className="text-[11px] font-bold uppercase tracking-wider" style={{ color: accent }}>
          {title}
        </h3>
        {trailing &&
          (onAction ? (
            <button
              type="button"
              onClick={onAction}
              className="text-[10px] hover:underline whitespace-nowrap"
              style={{ color: muted }}
            >
              {trailing}
            </button>
          ) : (
            <span className="text-[10px] whitespace-nowrap" style={{ color: muted }}>
              {trailing}
            </span>
          ))}
      </div>
    </div>
  );
}

function InfoLine({
  label,
  value,
  muted,
  text,
}: {
  label: string;
  value: string;
  muted: string;
  text: string;
}) {
  return (
    <div className="flex items-baseline gap-2">
      <span className="w-[82px] shrink-0 text-[11px]" style={{ color: muted }}>
        {label}
      </span>
      <span style={{ color: muted }}>:</span>
      <span className="min-w-0 flex-1 truncate font-medium" style={{ color: text }}>
        {value}
      </span>
    </div>
  );
}

function TerminalAppRow({
  index,
  app,
  palette,
  onClick,
}: {
  index: number;
  app: LauncherAppItem;
  palette: ReturnType<typeof resolveThemePalette>;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="flex min-h-[42px] w-full items-center gap-2.5 py-1.5 text-left transition-colors hover:opacity-85"
      style={{ borderBottom: `1px solid ${palette.divider}` }}
    >
      <span className="w-8 shrink-0 text-[11px] tabular-nums" style={{ color: palette.textMuted }}>
        [{String(index).padStart(2, '0')}]
      </span>
      <span
        className="flex h-6 w-6 shrink-0 items-center justify-center rounded border text-[10px] font-bold"
        style={{
          borderColor: palette.divider,
          backgroundColor: palette.accentSoft,
          color: palette.accent,
        }}
        aria-hidden="true"
      >
        {app.iconGlyph}
      </span>
      <span className="min-w-0 flex-1 truncate font-medium" style={{ color: palette.textPrimary }}>
        {app.label}
      </span>
      <ChevronRight className="h-3.5 w-3.5 shrink-0" style={{ color: palette.textMuted }} />
    </button>
  );
}

function ToggleRow({
  label,
  checked,
  palette,
  onToggle,
}: {
  label: string;
  checked: boolean;
  palette: ReturnType<typeof resolveThemePalette>;
  onToggle: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onToggle}
      role="switch"
      aria-checked={checked}
      className="flex min-h-[40px] w-full items-center justify-between text-left text-[12px]"
    >
      <span style={{ color: palette.textPrimary }}>{label}</span>
      <span
        className="rounded border px-2 py-0.5 text-[10px] font-bold"
        style={{
          borderColor: checked ? palette.accent : palette.divider,
          backgroundColor: checked ? palette.accentSoft : 'transparent',
          color: checked ? palette.accent : palette.textMuted,
        }}
      >
        {checked ? 'ON' : 'OFF'}
      </span>
    </button>
  );
}
