import { useCallback, useEffect, useMemo, useState } from 'react';
import { Download, RotateCcw, Smartphone } from 'lucide-react';
import { PhoneLauncherPreview } from './components/PhoneLauncherPreview';
import { SourceExplorer } from './components/SourceExplorer';
import { BuildGuide } from './components/BuildGuide';
import {
  DEFAULT_PREFERENCES,
  PREVIEW_NOTIFICATIONS,
  THEME_PRESETS,
  loadPreferencesFromStorage,
  recordAppLaunchHistory,
  savePreferencesToStorage,
  type LauncherAppItem,
  type LauncherNotificationItem,
  type LauncherPreferences,
  type LauncherScreenId,
  type ThemePresetId,
} from './utils/launcherLogic';
import { getAndroidProjectFiles } from './utils/projectFiles';
import { downloadAndroidProjectZip } from './utils/zipExporter';

type WorkbenchTab = 'launcher' | 'source' | 'guide';

const QUICK_SCREENS: Array<{ id: LauncherScreenId; label: string }> = [
  { id: 'home', label: 'Home' },
  { id: 'apps', label: 'Applications' },
  { id: 'recents', label: 'Recent Apps' },
  { id: 'device', label: 'Device Info' },
  { id: 'notifications', label: 'Notifications' },
  { id: 'settings', label: 'Settings & Themes' },
  { id: 'about', label: 'About' },
];

export default function App() {
  const projectFiles = useMemo(() => getAndroidProjectFiles(), []);
  const [activeTab, setActiveTab] = useState<WorkbenchTab>('launcher');
  const [selectedFilePath, setSelectedFilePath] = useState(
    '.github/workflows/android-apk.yml'
  );
  const [preferences, setPreferences] = useState<LauncherPreferences>(() => {
    if (typeof window === 'undefined') return DEFAULT_PREFERENCES;
    return loadPreferencesFromStorage(window.localStorage);
  });
  const [notifications, setNotifications] = useState<LauncherNotificationItem[]>(
    PREVIEW_NOTIFICATIONS
  );
  const [orientation, setOrientation] = useState<'portrait' | 'landscape'>('portrait');
  const [activeScreen, setActiveScreen] = useState<LauncherScreenId>('home');
  const [showBoot, setShowBoot] = useState<boolean>(() => {
    if (typeof window === 'undefined') return false;
    const params = new URLSearchParams(window.location.search);
    if (params.get('autostart') === '1') return false;
    return true;
  });
  const [isExporting, setIsExporting] = useState(false);
  const [exportNotice, setExportNotice] = useState<string | null>(null);

  useEffect(() => {
    savePreferencesToStorage(window.localStorage, preferences);
  }, [preferences]);

  useEffect(() => {
    if (!exportNotice) return;
    const t = window.setTimeout(() => setExportNotice(null), 3500);
    return () => window.clearTimeout(t);
  }, [exportNotice]);

  const handleUpdatePreferences = useCallback(
    (updater: (prev: LauncherPreferences) => LauncherPreferences) => {
      setPreferences((prev) => updater(prev));
    },
    []
  );

  const handleResetPreferences = useCallback(() => {
    setPreferences(DEFAULT_PREFERENCES);
  }, []);

  const handleLaunchApp = useCallback((app: LauncherAppItem) => {
    setPreferences((prev) => recordAppLaunchHistory(prev, app.packageName));
  }, []);

  const handleClearHistory = useCallback(() => {
    setPreferences((prev) => ({
      ...prev,
      recentPackageHistory: [],
      launchCounts: {},
    }));
  }, []);

  const handleDismissNotification = useCallback((key: string) => {
    setNotifications((prev) => prev.filter((item) => item.key !== key));
  }, []);

  const handleRestoreNotifications = useCallback(() => {
    setNotifications(PREVIEW_NOTIFICATIONS);
  }, []);

  const handleInspectFile = useCallback((path: string) => {
    setSelectedFilePath(path);
    setActiveTab('source');
  }, []);

  const handleDownloadZip = useCallback(async () => {
    setIsExporting(true);
    try {
      const sizeBytes = await downloadAndroidProjectZip(projectFiles);
      const kb = (sizeBytes / 1024).toFixed(1);
      setExportNotice(`Downloaded karal-terminal-os-android.zip (${projectFiles.length} files, ${kb} KB).`);
    } catch {
      setExportNotice('Could not generate project ZIP archive.');
    } finally {
      setIsExporting(false);
    }
  }, [projectFiles]);

  return (
    <div className="min-h-screen bg-[#0A0C0E] text-[#E6ECEF]">
      {/* Strict 3-zone Top Bar Contract */}
      <header className="sticky top-0 z-40 border-b border-[#1E2429] bg-[#0A0C0E]/95 backdrop-blur-sm">
        <div className="mx-auto flex h-14 max-w-[1360px] items-center justify-between gap-2 px-3 sm:h-16 sm:gap-8 sm:px-6">
          {/* Zone 1: Single-line Brand Wordmark */}
          <a
            href="#top"
            onClick={(e) => {
              e.preventDefault();
              setActiveTab('launcher');
            }}
            className="font-mono-jetbrains text-xs font-bold tracking-tight text-[#F1F5F9] whitespace-nowrap shrink-0 sm:text-base"
          >
            <span className="sm:hidden">KARAL OS</span>
            <span className="hidden sm:inline">KARAL TERMINAL OS</span>
          </a>

          {/* Zone 2: Concise single-line navigation links */}
          <nav
            className="flex h-full items-center gap-3 text-xs font-medium sm:gap-7 sm:text-sm"
            aria-label="Primary navigation"
          >
            {(
              [
                ['launcher', 'Launcher', 'App'],
                ['source', 'Source Code', 'Code'],
                ['guide', 'Build Guide', 'Guide'],
              ] as Array<[WorkbenchTab, string, string]>
            ).map(([tab, label, shortLabel]) => {
              const active = activeTab === tab;
              return (
                <button
                  key={tab}
                  type="button"
                  onClick={() => setActiveTab(tab)}
                  aria-current={active ? 'page' : undefined}
                  className={`relative flex h-full items-center whitespace-nowrap shrink-0 transition-colors ${
                    active ? 'text-[#F1F5F9]' : 'text-[#8B97A4] hover:text-[#E2E8F0]'
                  }`}
                >
                  <span className="sm:hidden">{shortLabel}</span>
                  <span className="hidden sm:inline">{label}</span>
                  {active && (
                    <span
                      className="absolute right-0 bottom-0 left-0 h-[2px] bg-[#34D399]"
                      aria-hidden="true"
                    />
                  )}
                </button>
              );
            })}
          </nav>

          {/* Zone 3: Primary Action */}
          <div className="shrink-0">
            <button
              type="button"
              onClick={handleDownloadZip}
              disabled={isExporting}
              className="inline-flex min-h-[34px] items-center gap-1.5 rounded-md bg-[#34D399] px-2.5 py-1.5 text-xs font-semibold text-[#04110C] transition-colors hover:bg-[#6EE7B7] disabled:opacity-60 whitespace-nowrap shrink-0 sm:min-h-[38px] sm:gap-2 sm:px-4 sm:py-2"
            >
              <Download className="h-3.5 w-3.5 shrink-0" />
              <span className="hidden sm:inline">
                {isExporting ? 'Exporting...' : 'Download ZIP'}
              </span>
              <span className="sm:hidden">ZIP</span>
            </button>
          </div>
        </div>
      </header>

      {exportNotice && (
        <div
          className="border-b border-[#1E2429] bg-[#101A16] px-4 py-2 text-center text-xs text-[#6EE7B7]"
          role="status"
        >
          {exportNotice}
        </div>
      )}

      {activeTab === 'launcher' && (
        <main className="mx-auto max-w-[1360px] px-4 py-6 sm:px-6 lg:py-10">
          <div
            className={`grid items-start gap-8 lg:gap-10 ${
              orientation === 'landscape'
                ? 'grid-cols-1'
                : 'grid-cols-1 lg:grid-cols-[minmax(0,1fr)_420px]'
            }`}
          >
            {/* Workbench Details & Quick Controls */}
            <div className="space-y-8">
              <div className="max-w-xl">
                <h1 className="text-3xl font-semibold tracking-tight text-[#F1F5F9] [text-wrap:balance] sm:text-4xl">
                  Touch-first terminal launcher for Android.
                </h1>
                <p className="mt-4 text-[15px] leading-relaxed text-[#94A3B8]">
                  A complete Kotlin, Jetpack Compose, and DataStore Android Home Launcher that gives smartphones a crisp Linux terminal visual identity—operated entirely through tapping, scrolling, and standard Android gestures.
                </p>
                <p className="mt-3 text-xs text-[#64748B] tabular-nums">
                  {projectFiles.length} project files · Android 16 (API 36) · Min SDK 26 · 100% offline · GitHub Actions APK CI
                </p>
              </div>

              {/* Screen switcher */}
              <div className="space-y-3 border-t border-[#1E2429] pt-6">
                <h2 className="text-xs font-semibold text-[#94A3B8]">Launcher Screens</h2>
                <div className="flex flex-wrap gap-2">
                  {QUICK_SCREENS.map((item) => {
                    const active = !showBoot && activeScreen === item.id;
                    return (
                      <button
                        key={item.id}
                        type="button"
                        onClick={() => {
                          setShowBoot(false);
                          setActiveScreen(item.id);
                        }}
                        className={`min-h-[38px] rounded-md border px-3 text-xs font-medium transition-colors whitespace-nowrap ${
                          active
                            ? 'border-[#34D399]/70 bg-[#34D399]/10 text-[#6EE7B7]'
                            : 'border-[#252C33] bg-[#111518] text-[#CBD5E1] hover:border-[#3A454F]'
                        }`}
                      >
                        {item.label}
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Live Theme & Hardware Preview Controls */}
              <div className="grid grid-cols-1 gap-6 border-t border-[#1E2429] pt-6 sm:grid-cols-2">
                <div className="space-y-3">
                  <h2 className="text-xs font-semibold text-[#94A3B8]">Terminal Theme</h2>
                  <div className="flex flex-wrap gap-2">
                    {THEME_PRESETS.map((preset) => {
                      const active = preferences.themePreset === preset.id;
                      return (
                        <button
                          key={preset.id}
                          type="button"
                          onClick={() =>
                            handleUpdatePreferences((prev) => ({
                              ...prev,
                              themePreset: preset.id as ThemePresetId,
                            }))
                          }
                          aria-pressed={active}
                          className={`inline-flex min-h-[36px] items-center gap-2 rounded-md border px-2.5 text-xs font-medium transition-colors ${
                            active
                              ? 'border-[#34D399]/70 bg-[#141A1D] text-[#F1F5F9]'
                              : 'border-[#252C33] bg-[#111518] text-[#94A3B8] hover:text-[#E2E8F0]'
                          }`}
                        >
                          <span
                            className="h-2.5 w-2.5 rounded-sm"
                            style={{ backgroundColor: preset.primaryHex }}
                          />
                          {preset.name.split(' ')[0]}
                        </button>
                      );
                    })}
                  </div>
                </div>

                <div className="space-y-3">
                  <h2 className="text-xs font-semibold text-[#94A3B8]">Device Preview</h2>
                  <div className="flex flex-wrap gap-2">
                    <button
                      type="button"
                      onClick={() =>
                        setOrientation((prev) => (prev === 'portrait' ? 'landscape' : 'portrait'))
                      }
                      className="inline-flex min-h-[36px] items-center gap-1.5 rounded-md border border-[#252C33] bg-[#111518] px-3 text-xs font-medium text-[#CBD5E1] transition-colors hover:border-[#3A454F]"
                    >
                      <Smartphone className="h-3.5 w-3.5" />
                      {orientation === 'portrait' ? 'Landscape' : 'Portrait'}
                    </button>
                    <button
                      type="button"
                      onClick={() => setShowBoot(true)}
                      className="inline-flex min-h-[36px] items-center gap-1.5 rounded-md border border-[#252C33] bg-[#111518] px-3 text-xs font-medium text-[#CBD5E1] transition-colors hover:border-[#3A454F]"
                    >
                      <RotateCcw className="h-3.5 w-3.5" />
                      Replay Boot
                    </button>
                  </div>
                </div>
              </div>

              {/* Project Highlights */}
              <div className="grid grid-cols-1 gap-4 border-t border-[#1E2429] pt-6 sm:grid-cols-3">
                <div>
                  <p className="text-xs font-semibold text-[#F1F5F9]">Real Home Launcher</p>
                  <p className="mt-1 text-xs leading-relaxed text-[#94A3B8]">
                    Declares HOME intent filter, PackageManager discovery, and app shortcuts without root.
                  </p>
                </div>
                <div>
                  <p className="text-xs font-semibold text-[#F1F5F9]">Offline DataStore</p>
                  <p className="mt-1 text-xs leading-relaxed text-[#94A3B8]">
                    Zero Firebase, zero accounts, zero analytics. All preferences stay on the phone.
                  </p>
                </div>
                <div>
                  <p className="text-xs font-semibold text-[#F1F5F9]">Automated APK CI</p>
                  <p className="mt-1 text-xs leading-relaxed text-[#94A3B8]">
                    Validates Gradle, runs unit tests and lint, and uploads debug/release APKs on GitHub Actions.
                  </p>
                </div>
              </div>

              <div className="flex flex-wrap gap-3 pt-1">
                <button
                  type="button"
                  onClick={() => handleInspectFile('app/src/main/AndroidManifest.xml')}
                  className="text-xs font-medium text-[#34D399] hover:text-[#6EE7B7]"
                >
                  Inspect AndroidManifest.xml →
                </button>
                <button
                  type="button"
                  onClick={() => handleInspectFile('.github/workflows/android-apk.yml')}
                  className="text-xs font-medium text-[#CBD5E1] hover:text-[#34D399]"
                >
                  Inspect GitHub Actions YAML →
                </button>
              </div>
            </div>

            {/* Interactive Phone Preview */}
            <div className="w-full">
              <PhoneLauncherPreview
                preferences={preferences}
                notifications={notifications}
                orientation={orientation}
                showBoot={showBoot}
                onFinishBoot={() => setShowBoot(false)}
                onUpdatePreferences={handleUpdatePreferences}
                onResetPreferences={handleResetPreferences}
                onLaunchApp={handleLaunchApp}
                onClearHistory={handleClearHistory}
                onDismissNotification={handleDismissNotification}
                onRestoreNotifications={handleRestoreNotifications}
                activeScreen={activeScreen}
                onSelectScreen={(screen) => {
                  setShowBoot(false);
                  setActiveScreen(screen);
                }}
              />
            </div>
          </div>
        </main>
      )}

      {activeTab === 'source' && (
        <main>
          <SourceExplorer
            files={projectFiles}
            selectedPath={selectedFilePath}
            onSelectPath={setSelectedFilePath}
          />
        </main>
      )}

      {activeTab === 'guide' && (
        <main>
          <BuildGuide
            fileCount={projectFiles.length}
            onInspectFile={handleInspectFile}
            onDownloadZip={handleDownloadZip}
            isExporting={isExporting}
          />
        </main>
      )}

      <footer className="mt-10 border-t border-[#1E2429] py-6">
        <div className="mx-auto flex max-w-[1360px] flex-wrap items-center justify-between gap-4 px-4 text-xs text-[#64748B] sm:px-6">
          <span>KARAL TERMINAL OS · Kotlin & Jetpack Compose Android Launcher</span>
          <span>Offline-first · API 26–36 · MIT / Apache 2.0 ready</span>
        </div>
      </footer>
    </div>
  );
}
