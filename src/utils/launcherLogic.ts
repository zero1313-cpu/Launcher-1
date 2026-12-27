export type ThemePresetId = 'GREEN' | 'AMBER' | 'WHITE' | 'BLUE' | 'CUSTOM';
export type FontFamilyId = 'jetbrains' | 'ibm' | 'space' | 'system';
export type ClockFormatId = '24h' | '12h';
export type AppSortOrderId = 'alpha' | 'recent';
export type WallpaperModeId = 'solid' | 'grid';
export type LauncherScreenId =
  | 'home'
  | 'apps'
  | 'recents'
  | 'device'
  | 'notifications'
  | 'settings'
  | 'about';

export interface LauncherPreferences {
  themePreset: ThemePresetId;
  customAccentHex: string;
  isDarkMode: boolean;
  fontSizePx: number;
  fontFamily: FontFamilyId;
  animationsEnabled: boolean;
  bootAnimationEnabled: boolean;
  bootGreeting: string;
  clockFormat: ClockFormatId;
  showSystemInfo: boolean;
  wallpaperMode: WallpaperModeId;
  wallpaperOverlayAlpha: number;
  recentPackageHistory: string[];
  launchCounts: Record<string, number>;
}

export interface LauncherAppItem {
  id: string;
  label: string;
  packageName: string;
  category: string;
  iconGlyph: string;
  shortcuts: string[];
  restricted?: boolean;
}

export interface LauncherNotificationItem {
  key: string;
  appName: string;
  packageName: string;
  title: string;
  text: string;
  timestampLabel: string;
  isClearable: boolean;
}

export interface ResolvedThemePalette {
  presetId: ThemePresetId;
  background: string;
  surface: string;
  surfaceElevated: string;
  accent: string;
  accentSoft: string;
  textPrimary: string;
  textMuted: string;
  divider: string;
  onAccent: string;
  isDark: boolean;
  fontClassName: string;
}

export interface ThemePresetDefinition {
  id: Exclude<ThemePresetId, 'CUSTOM'>;
  name: string;
  primaryHex: string;
  darkBg: string;
  darkSurface: string;
  lightBg: string;
  lightSurface: string;
}

export const THEME_PRESETS: ThemePresetDefinition[] = [
  {
    id: 'GREEN',
    name: 'Green Terminal',
    primaryHex: '#00E676',
    darkBg: '#000000',
    darkSurface: '#070D0A',
    lightBg: '#F4F7F5',
    lightSurface: '#FFFFFF',
  },
  {
    id: 'AMBER',
    name: 'Amber Terminal',
    primaryHex: '#FFB300',
    darkBg: '#000000',
    darkSurface: '#0D0A04',
    lightBg: '#FBF8F1',
    lightSurface: '#FFFFFF',
  },
  {
    id: 'WHITE',
    name: 'White Monochrome',
    primaryHex: '#E5E7EB',
    darkBg: '#000000',
    darkSurface: '#0B0C0E',
    lightBg: '#F5F5F5',
    lightSurface: '#FFFFFF',
  },
  {
    id: 'BLUE',
    name: 'Blue Kali',
    primaryHex: '#38BDF8',
    darkBg: '#000000',
    darkSurface: '#050B11',
    lightBg: '#F2F7FB',
    lightSurface: '#FFFFFF',
  },
];

export const CUSTOM_ACCENT_SWATCHES = [
  '#00E676',
  '#FFB300',
  '#38BDF8',
  '#E5E7EB',
  '#F97316',
  '#A78BFA',
];

export const DEFAULT_PREFERENCES: LauncherPreferences = {
  themePreset: 'GREEN',
  customAccentHex: '#00E676',
  isDarkMode: true,
  fontSizePx: 13,
  fontFamily: 'jetbrains',
  animationsEnabled: true,
  bootAnimationEnabled: true,
  bootGreeting: 'Welcome back. Touch any module to begin.',
  clockFormat: '24h',
  showSystemInfo: true,
  wallpaperMode: 'solid',
  wallpaperOverlayAlpha: 0.84,
  recentPackageHistory: [
    'com.android.dialer',
    'com.google.android.apps.messaging',
    'com.android.chrome',
  ],
  launchCounts: {
    'com.android.dialer': 14,
    'com.google.android.apps.messaging': 9,
    'com.android.chrome': 22,
    'com.android.settings': 6,
  },
};

export const PREFERENCES_STORAGE_KEY = 'karal_terminal_os_prefs_v1';

export const PREVIEW_APPS: LauncherAppItem[] = [
  {
    id: 'calc',
    label: 'Calculator',
    packageName: 'com.google.android.calculator',
    category: 'Utilities',
    iconGlyph: '+=',
    shortcuts: ['Scientific Mode', 'History'],
  },
  {
    id: 'calendar',
    label: 'Calendar',
    packageName: 'com.google.android.calendar',
    category: 'Productivity',
    iconGlyph: '31',
    shortcuts: ['New Event', 'New Task'],
  },
  {
    id: 'camera',
    label: 'Camera',
    packageName: 'com.android.camera2',
    category: 'Media',
    iconGlyph: '[]',
    shortcuts: ['Take Selfie', 'Record Video'],
  },
  {
    id: 'chrome',
    label: 'Chrome',
    packageName: 'com.android.chrome',
    category: 'Internet',
    iconGlyph: 'WW',
    shortcuts: ['New Tab', 'Incognito Tab'],
  },
  {
    id: 'clock',
    label: 'Clock',
    packageName: 'com.google.android.deskclock',
    category: 'Utilities',
    iconGlyph: '00',
    shortcuts: ['Create Alarm', 'Start Timer'],
  },
  {
    id: 'contacts',
    label: 'Contacts',
    packageName: 'com.google.android.contacts',
    category: 'Communication',
    iconGlyph: 'ID',
    shortcuts: ['Add Contact'],
  },
  {
    id: 'files',
    label: 'Files',
    packageName: 'com.google.android.apps.nbu.files',
    category: 'Utilities',
    iconGlyph: '/d',
    shortcuts: ['Downloads', 'Clean Space'],
  },
  {
    id: 'gallery',
    label: 'Gallery',
    packageName: 'com.google.android.apps.photos',
    category: 'Media',
    iconGlyph: 'IM',
    shortcuts: ['Screenshots', 'Favorites'],
  },
  {
    id: 'maps',
    label: 'Maps',
    packageName: 'com.google.android.apps.maps',
    category: 'Navigation',
    iconGlyph: 'XY',
    shortcuts: ['Home Route', 'Work Route'],
  },
  {
    id: 'messages',
    label: 'Messages',
    packageName: 'com.google.android.apps.messaging',
    category: 'Communication',
    iconGlyph: 'TX',
    shortcuts: ['New Conversation', 'Archived'],
  },
  {
    id: 'music',
    label: 'Music Player',
    packageName: 'com.android.music',
    category: 'Media',
    iconGlyph: '>>',
    shortcuts: ['Offline Library', 'Liked Tracks'],
  },
  {
    id: 'notes',
    label: 'Notes',
    packageName: 'com.karal.notes',
    category: 'Productivity',
    iconGlyph: 'NT',
    shortcuts: ['Quick Note', 'Checklist'],
  },
  {
    id: 'phone',
    label: 'Phone',
    packageName: 'com.android.dialer',
    category: 'Communication',
    iconGlyph: 'PH',
    shortcuts: ['Keypad', 'Voicemail', 'Recents'],
  },
  {
    id: 'settings',
    label: 'Settings',
    packageName: 'com.android.settings',
    category: 'System',
    iconGlyph: 'CF',
    shortcuts: ['Wi-Fi', 'Battery', 'Display'],
  },
  {
    id: 'whatsapp',
    label: 'WhatsApp',
    packageName: 'com.whatsapp',
    category: 'Communication',
    iconGlyph: 'WA',
    shortcuts: ['Camera', 'Search Chats'],
  },
  {
    id: 'systemui',
    label: 'Carrier Config (Restricted)',
    packageName: 'com.android.carrierdefaultapp',
    category: 'System',
    iconGlyph: '--',
    shortcuts: [],
    restricted: true,
  },
];

export const PREVIEW_NOTIFICATIONS: LauncherNotificationItem[] = [
  {
    key: 'notif-1',
    appName: 'Messages',
    packageName: 'com.google.android.apps.messaging',
    title: 'Dev Ops Build Alerts',
    text: 'Debug APK workflow queued on ubuntu-latest for branch main.',
    timestampLabel: '22:41',
    isClearable: true,
  },
  {
    key: 'notif-2',
    appName: 'Calendar',
    packageName: 'com.google.android.calendar',
    title: 'Release Checklist Review',
    text: 'Tomorrow at 10:00 AM — Verify Android 16 package visibility and lint output.',
    timestampLabel: '21:18',
    isClearable: true,
  },
  {
    key: 'notif-3',
    appName: 'Android System',
    packageName: 'android',
    title: 'USB Debugging Ready',
    text: 'Connected for local Android Studio deployment.',
    timestampLabel: '19:54',
    isClearable: false,
  },
];

export function sanitizeHexColor(hex: string, fallback = '#00E676'): string {
  const trimmed = hex.trim();
  if (/^#[0-9A-Fa-f]{6}$/.test(trimmed)) {
    return trimmed.toUpperCase();
  }
  return fallback;
}

export function hexToRgba(hex: string, alpha: number): string {
  const valid = sanitizeHexColor(hex);
  const r = parseInt(valid.slice(1, 3), 16);
  const g = parseInt(valid.slice(3, 5), 16);
  const b = parseInt(valid.slice(5, 7), 16);
  return `rgba(${r}, ${g}, ${b}, ${alpha})`;
}

function darkenHex(hex: string, factor: number): string {
  const valid = sanitizeHexColor(hex);
  const r = Math.round(parseInt(valid.slice(1, 3), 16) * factor);
  const g = Math.round(parseInt(valid.slice(3, 5), 16) * factor);
  const b = Math.round(parseInt(valid.slice(5, 7), 16) * factor);
  return `#${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}`.toUpperCase();
}

export function resolveThemePalette(prefs: LauncherPreferences): ResolvedThemePalette {
  const preset =
    THEME_PRESETS.find((p) => p.id === prefs.themePreset) ?? THEME_PRESETS[0];

  const baseAccent =
    prefs.themePreset === 'CUSTOM'
      ? sanitizeHexColor(prefs.customAccentHex)
      : preset.primaryHex;

  const isDark = prefs.isDarkMode;
  const accent = isDark
    ? baseAccent
    : prefs.themePreset === 'WHITE'
      ? '#1F2937'
      : darkenHex(baseAccent, 0.56);

  const fontClassMap: Record<FontFamilyId, string> = {
    jetbrains: 'font-mono-jetbrains',
    ibm: 'font-mono-ibm',
    space: 'font-mono-space',
    system: 'font-mono-system',
  };

  return {
    presetId: prefs.themePreset,
    background: isDark ? preset.darkBg : preset.lightBg,
    surface: isDark ? preset.darkSurface : preset.lightSurface,
    surfaceElevated: isDark ? '#0E1412' : '#E8ECEF',
    accent,
    accentSoft: hexToRgba(accent, isDark ? 0.16 : 0.12),
    textPrimary: isDark ? accent : '#0F172A',
    textMuted: isDark ? hexToRgba(accent, 0.68) : '#475569',
    divider: hexToRgba(accent, isDark ? 0.24 : 0.22),
    onAccent: isDark ? '#040605' : '#FFFFFF',
    isDark,
    fontClassName: fontClassMap[prefs.fontFamily],
  };
}

export function filterAndSortApps(
  apps: LauncherAppItem[],
  query: string,
  sortOrder: AppSortOrderId,
  recentHistory: string[]
): LauncherAppItem[] {
  const trimmed = query.trim().toLowerCase();
  const filtered = trimmed
    ? apps.filter(
        (app) =>
          app.label.toLowerCase().includes(trimmed) ||
          app.packageName.toLowerCase().includes(trimmed) ||
          app.category.toLowerCase().includes(trimmed)
      )
    : [...apps];

  if (sortOrder === 'alpha') {
    return filtered.sort((a, b) => a.label.localeCompare(b.label));
  }

  const rank = new Map<string, number>();
  recentHistory.forEach((pkg, idx) => rank.set(pkg, idx));

  return filtered.sort((a, b) => {
    const rankA = rank.has(a.packageName) ? rank.get(a.packageName)! : Number.MAX_SAFE_INTEGER;
    const rankB = rank.has(b.packageName) ? rank.get(b.packageName)! : Number.MAX_SAFE_INTEGER;
    if (rankA !== rankB) return rankA - rankB;
    return a.label.localeCompare(b.label);
  });
}

export function recordAppLaunchHistory(
  prefs: LauncherPreferences,
  packageName: string,
  maxRecent = 20
): LauncherPreferences {
  const updatedRecent = [
    packageName,
    ...prefs.recentPackageHistory.filter((pkg) => pkg !== packageName),
  ].slice(0, maxRecent);

  const updatedCounts = {
    ...prefs.launchCounts,
    [packageName]: (prefs.launchCounts[packageName] ?? 0) + 1,
  };

  return {
    ...prefs,
    recentPackageHistory: updatedRecent,
    launchCounts: updatedCounts,
  };
}

export function formatLauncherClock(date: Date, format: ClockFormatId): string {
  const rawHours = date.getHours();
  const minutes = String(date.getMinutes()).padStart(2, '0');
  const seconds = String(date.getSeconds()).padStart(2, '0');

  if (format === '24h') {
    return `${String(rawHours).padStart(2, '0')}:${minutes}:${seconds}`;
  }

  const suffix = rawHours >= 12 ? 'PM' : 'AM';
  const hours12 = rawHours % 12 === 0 ? 12 : rawHours % 12;
  return `${String(hours12).padStart(2, '0')}:${minutes}:${seconds} ${suffix}`;
}

export function formatLauncherDate(date: Date): string {
  return date.toLocaleDateString('en-US', {
    weekday: 'short',
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  });
}

export function loadPreferencesFromStorage(storage: Pick<Storage, 'getItem'>): LauncherPreferences {
  try {
    const raw = storage.getItem(PREFERENCES_STORAGE_KEY);
    if (!raw) return DEFAULT_PREFERENCES;
    const parsed = JSON.parse(raw) as Partial<LauncherPreferences>;
    return {
      ...DEFAULT_PREFERENCES,
      ...parsed,
      customAccentHex: sanitizeHexColor(parsed.customAccentHex ?? DEFAULT_PREFERENCES.customAccentHex),
      fontSizePx: Math.min(18, Math.max(10, Number(parsed.fontSizePx ?? DEFAULT_PREFERENCES.fontSizePx))),
      wallpaperOverlayAlpha: Math.min(
        1,
        Math.max(0.35, Number(parsed.wallpaperOverlayAlpha ?? DEFAULT_PREFERENCES.wallpaperOverlayAlpha))
      ),
      recentPackageHistory: Array.isArray(parsed.recentPackageHistory)
        ? parsed.recentPackageHistory.filter((item): item is string => typeof item === 'string')
        : DEFAULT_PREFERENCES.recentPackageHistory,
      launchCounts:
        parsed.launchCounts && typeof parsed.launchCounts === 'object'
          ? parsed.launchCounts
          : DEFAULT_PREFERENCES.launchCounts,
    };
  } catch {
    return DEFAULT_PREFERENCES;
  }
}

export function savePreferencesToStorage(
  storage: Pick<Storage, 'setItem'>,
  prefs: LauncherPreferences
): void {
  try {
    storage.setItem(PREFERENCES_STORAGE_KEY, JSON.stringify(prefs));
  } catch {
    // Ignore storage quota errors cleanly
  }
}
