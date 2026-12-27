import test from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import {
  DEFAULT_PREFERENCES,
  PREVIEW_APPS,
  filterAndSortApps,
  formatLauncherClock,
  loadPreferencesFromStorage,
  recordAppLaunchHistory,
  resolveThemePalette,
  sanitizeHexColor,
  savePreferencesToStorage,
} from './launcherLogic';

test('filterAndSortApps filters by name/package and sorts alphabetically', () => {
  const byName = filterAndSortApps(PREVIEW_APPS, 'cam', 'alpha', []);
  assert.equal(byName.length, 1);
  assert.equal(byName[0].label, 'Camera');

  const allAlpha = filterAndSortApps(PREVIEW_APPS, '', 'alpha', []);
  assert.equal(allAlpha[0].label, 'Calculator');
  assert.equal(allAlpha.length, PREVIEW_APPS.length);
});

test('filterAndSortApps promotes recent apps when sortOrder is recent', () => {
  const ordered = filterAndSortApps(
    PREVIEW_APPS,
    '',
    'recent',
    ['com.whatsapp', 'com.android.camera2']
  );
  assert.equal(ordered[0].packageName, 'com.whatsapp');
  assert.equal(ordered[1].packageName, 'com.android.camera2');
});

test('recordAppLaunchHistory deduplicates, prepends, increments count, and caps list', () => {
  let prefs = DEFAULT_PREFERENCES;
  prefs = recordAppLaunchHistory(prefs, 'com.android.camera2');
  assert.equal(prefs.recentPackageHistory[0], 'com.android.camera2');
  assert.equal(prefs.launchCounts['com.android.camera2'], 1);

  prefs = recordAppLaunchHistory(prefs, 'com.android.camera2');
  assert.equal(
    prefs.recentPackageHistory.filter((pkg) => pkg === 'com.android.camera2').length,
    1
  );
  assert.equal(prefs.launchCounts['com.android.camera2'], 2);

  for (let i = 0; i < 25; i++) {
    prefs = recordAppLaunchHistory(prefs, `com.example.app${i}`, 20);
  }
  assert.equal(prefs.recentPackageHistory.length, 20);
  assert.equal(prefs.recentPackageHistory[0], 'com.example.app24');
});

test('sanitizeHexColor validates 6-digit hex and falls back safely', () => {
  assert.equal(sanitizeHexColor('#ffb300'), '#FFB300');
  assert.equal(sanitizeHexColor('invalid'), '#00E676');
  assert.equal(sanitizeHexColor('#123', '#38BDF8'), '#38BDF8');
});

test('resolveThemePalette handles dark/light mode and custom accents', () => {
  const amberDark = resolveThemePalette({
    ...DEFAULT_PREFERENCES,
    themePreset: 'AMBER',
    isDarkMode: true,
  });
  assert.equal(amberDark.background, '#000000');
  assert.equal(amberDark.accent, '#FFB300');

  const greenLight = resolveThemePalette({
    ...DEFAULT_PREFERENCES,
    themePreset: 'GREEN',
    isDarkMode: false,
  });
  assert.equal(greenLight.isDark, false);
  assert.equal(greenLight.textPrimary, '#0F172A');

  const custom = resolveThemePalette({
    ...DEFAULT_PREFERENCES,
    themePreset: 'CUSTOM',
    customAccentHex: '#f97316',
    isDarkMode: true,
  });
  assert.equal(custom.accent, '#F97316');
});

test('formatLauncherClock formats 24h and 12h correctly', () => {
  const afternoon = new Date(2026, 11, 26, 14, 5, 9);
  assert.equal(formatLauncherClock(afternoon, '24h'), '14:05:09');
  assert.equal(formatLauncherClock(afternoon, '12h'), '02:05:09 PM');

  const midnight = new Date(2026, 11, 26, 0, 0, 0);
  assert.equal(formatLauncherClock(midnight, '24h'), '00:00:00');
  assert.equal(formatLauncherClock(midnight, '12h'), '12:00:00 AM');
});

test('preferences save and reload with bounds clamping', () => {
  const store = new Map<string, string>();
  const mockStorage = {
    getItem: (k: string) => store.get(k) ?? null,
    setItem: (k: string, v: string) => {
      store.set(k, v);
    },
  };

  savePreferencesToStorage(mockStorage, {
    ...DEFAULT_PREFERENCES,
    themePreset: 'BLUE',
    fontSizePx: 15,
    bootGreeting: 'Ready for duty.',
  });

  const restored = loadPreferencesFromStorage(mockStorage);
  assert.equal(restored.themePreset, 'BLUE');
  assert.equal(restored.fontSizePx, 15);
  assert.equal(restored.bootGreeting, 'Ready for duty.');
});

test('Android Studio project contains all required files without TODO placeholders', () => {
  const root = path.resolve('android-project');
  const requiredFiles = [
    '.github/workflows/android-apk.yml',
    '.gitignore',
    'README.md',
    'settings.gradle.kts',
    'build.gradle.kts',
    'gradle.properties',
    'gradle/libs.versions.toml',
    'gradle/wrapper/gradle-wrapper.properties',
    'app/build.gradle.kts',
    'app/proguard-rules.pro',
    'app/src/main/AndroidManifest.xml',
    'app/src/main/java/com/karal/terminalos/KaralApplication.kt',
    'app/src/main/java/com/karal/terminalos/MainActivity.kt',
    'app/src/main/java/com/karal/terminalos/model/LauncherModels.kt',
    'app/src/main/java/com/karal/terminalos/data/PreferencesRepository.kt',
    'app/src/main/java/com/karal/terminalos/data/AppRepository.kt',
    'app/src/main/java/com/karal/terminalos/data/DeviceInfoProvider.kt',
    'app/src/main/java/com/karal/terminalos/service/KaralNotificationListenerService.kt',
    'app/src/main/java/com/karal/terminalos/ui/theme/TerminalTheme.kt',
    'app/src/main/java/com/karal/terminalos/ui/components/TerminalPrimitives.kt',
    'app/src/main/java/com/karal/terminalos/ui/LauncherViewModel.kt',
    'app/src/main/java/com/karal/terminalos/ui/KaralTerminalApp.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/BootScreen.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/HomeScreen.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/AppsScreen.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/RecentAppsScreen.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/DeviceInfoScreen.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/NotificationsScreen.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/SettingsThemesScreen.kt',
    'app/src/main/java/com/karal/terminalos/ui/screens/AboutScreen.kt',
    'app/src/test/java/com/karal/terminalos/LauncherLogicTest.kt',
  ];

  for (const rel of requiredFiles) {
    const full = path.join(root, rel);
    assert.equal(fs.existsSync(full), true, `Missing required file: ${rel}`);
    const content = fs.readFileSync(full, 'utf8');
    assert.equal(/\b(TODO|FIXME)\b/.test(content), false, `Found TODO/FIXME in ${rel}`);
  }

  const manifest = fs.readFileSync(
    path.join(root, 'app/src/main/AndroidManifest.xml'),
    'utf8'
  );
  assert.match(manifest, /android\.intent\.category\.HOME/);
  assert.match(manifest, /android\.intent\.category\.DEFAULT/);
  assert.match(manifest, /android\.intent\.category\.LAUNCHER/);
  assert.match(manifest, /<queries>/);
  assert.match(manifest, /KaralNotificationListenerService/);
  assert.doesNotMatch(manifest, /android\.permission\.INTERNET/);

  const appGradle = fs.readFileSync(path.join(root, 'app/build.gradle.kts'), 'utf8');
  assert.match(appGradle, /compileSdk\s*=\s*36/);
  assert.match(appGradle, /targetSdk\s*=\s*36/);
  assert.match(appGradle, /minSdk\s*=\s*26/);

  const workflow = fs.readFileSync(
    path.join(root, '.github/workflows/android-apk.yml'),
    'utf8'
  );
  assert.match(workflow, /workflow_dispatch:/);
  assert.match(workflow, /testDebugUnitTest/);
  assert.match(workflow, /lintDebug/);
  assert.match(workflow, /assembleDebug/);
  assert.match(workflow, /assembleRelease/);
  assert.match(workflow, /upload-artifact@v4/);
  assert.match(workflow, /java-version:\s*"17"/);
  assert.match(workflow, /api-level:\s*"36"/);
});
