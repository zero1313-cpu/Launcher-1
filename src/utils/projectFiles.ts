// Imports every file in /android-project/ as raw text so both the interactive
// Source Explorer and the one-click ZIP export serve the exact real project files.
import workflowYaml from '../../android-project/.github/workflows/android-apk.yml?raw';
import gitignoreContent from '../../android-project/.gitignore?raw';

const globbedFiles = import.meta.glob<string>('/android-project/**/*', {
  query: '?raw',
  import: 'default',
  eager: true,
});

export interface ProjectFileEntry {
  path: string;
  content: string;
  language: string;
  sizeBytes: number;
  lineCount: number;
}

function detectLanguage(path: string): string {
  if (path.endsWith('.kt') || path.endsWith('.kts')) return 'kotlin';
  if (path.endsWith('.xml')) return 'xml';
  if (path.endsWith('.yml') || path.endsWith('.yaml')) return 'yaml';
  if (path.endsWith('.md')) return 'markdown';
  if (path.endsWith('.toml')) return 'toml';
  if (path.endsWith('.properties') || path.endsWith('.pro')) return 'properties';
  return 'text';
}

export function getAndroidProjectFiles(): ProjectFileEntry[] {
  const map = new Map<string, string>();

  // Guarantee dotfiles (sometimes skipped by Vite glob) are always bundled
  map.set('.github/workflows/android-apk.yml', workflowYaml);
  map.set('.gitignore', gitignoreContent);

  Object.entries(globbedFiles).forEach(([fullPath, raw]) => {
    const clean = fullPath.replace(/^\/android-project\//, '');
    if (clean && typeof raw === 'string') {
      map.set(clean, raw);
    }
  });

  return Array.from(map.entries())
    .sort(([a], [b]) => a.localeCompare(b))
    .map(([path, content]) => ({
      path,
      content,
      language: detectLanguage(path),
      sizeBytes: new TextEncoder().encode(content).length,
      lineCount: content.split('\n').length,
    }));
}

export const ANDROID_QA_CHECKS = [
  {
    id: 'home-intent',
    title: 'Real HOME launcher intent filter',
    detail: 'AndroidManifest.xml declares ACTION_MAIN, CATEGORY_HOME, CATEGORY_DEFAULT, and CATEGORY_LAUNCHER.',
    filePath: 'app/src/main/AndroidManifest.xml',
  },
  {
    id: 'package-visibility',
    title: 'Android 11–16 package visibility',
    detail: 'Explicit <queries> block discovers all launchable activities without broad storage or root permissions.',
    filePath: 'app/src/main/AndroidManifest.xml',
  },
  {
    id: 'sdk-36',
    title: 'Android 16 (API 36) target & AGP 8.9.1',
    detail: 'compileSdk = 36, targetSdk = 36, minSdk = 26, Kotlin 2.1.20, Compose BOM 2025.04.01.',
    filePath: 'app/build.gradle.kts',
  },
  {
    id: 'datastore',
    title: '100% offline DataStore persistence',
    detail: 'Themes, font settings, clock format, boot greeting, and recent apps persist locally with zero network calls.',
    filePath: 'app/src/main/java/com/karal/terminalos/data/PreferencesRepository.kt',
  },
  {
    id: 'notifications',
    title: 'Explicit-consent NotificationListenerService',
    detail: 'Binds with user approval and clearly documents Android system notification shade boundaries.',
    filePath: 'app/src/main/java/com/karal/terminalos/service/KaralNotificationListenerService.kt',
  },
  {
    id: 'ci-workflow',
    title: 'GitHub Actions APK workflow',
    detail: 'Runs on push/PR/manual dispatch using JDK 17, Android SDK 36, Gradle caching, tests, lint, and artifact upload.',
    filePath: '.github/workflows/android-apk.yml',
  },
] as const;
