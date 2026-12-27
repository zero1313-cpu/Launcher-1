import { ArrowUpRight, CheckCircle2, Download } from 'lucide-react';
import { ANDROID_QA_CHECKS } from '../utils/projectFiles';

interface BuildGuideProps {
  fileCount: number;
  onInspectFile: (path: string) => void;
  onDownloadZip: () => void;
  isExporting: boolean;
}

const PIPELINE_STEPS = [
  {
    index: '01',
    title: 'JDK 17 & Android SDK 36',
    detail: 'Configures Eclipse Temurin JDK 17 and installs platforms;android-36 plus build-tools;36.0.0 on ubuntu-latest.',
  },
  {
    index: '02',
    title: 'Gradle 8.11.1 with Cache',
    detail: 'Uses gradle/actions/setup-gradle@v4 for cached dependency resolution without requiring a committed binary wrapper.',
  },
  {
    index: '03',
    title: 'Validation, Tests & Lint',
    detail: 'Executes gradle tasks, testDebugUnitTest, and lintDebug with abortOnError enabled so real issues stop the build.',
  },
  {
    index: '04',
    title: 'Debug & Release APK Upload',
    detail: 'Builds app-debug.apk with zero secrets, optionally signs release APK when keystore secrets are set, and uploads artifacts.',
  },
];

const SIGNING_SECRETS = [
  { name: 'ANDROID_KEYSTORE_BASE64', desc: 'Base64-encoded release .jks or .keystore file.' },
  { name: 'ANDROID_KEYSTORE_PASSWORD', desc: 'Password protecting the keystore archive.' },
  { name: 'KEY_ALIAS', desc: 'Signing key alias stored inside the keystore.' },
  { name: 'KEY_PASSWORD', desc: 'Password for the signing key alias.' },
];

export function BuildGuide({
  fileCount,
  onInspectFile,
  onDownloadZip,
  isExporting,
}: BuildGuideProps) {
  return (
    <div className="mx-auto w-full max-w-[1120px] space-y-12 px-4 py-8 sm:px-6">
      <section className="flex flex-wrap items-end justify-between gap-6 border-b border-[#1E2429] pb-8">
        <div className="max-w-2xl">
          <h1 className="text-3xl font-semibold tracking-tight text-[#F1F5F9] [text-wrap:balance]">
            Android Build & GitHub Actions APK Guide
          </h1>
          <p className="mt-3 text-[15px] leading-relaxed text-[#94A3B8]">
            Export the {fileCount}-file Android Studio project, push it to GitHub, and download an installable APK directly from the GitHub Actions Artifacts panel—no local SDK required for debug builds.
          </p>
        </div>
        <button
          type="button"
          onClick={onDownloadZip}
          disabled={isExporting}
          className="inline-flex min-h-[44px] items-center gap-2 rounded-lg bg-[#34D399] px-5 py-2.5 text-sm font-semibold text-[#04110C] transition-colors hover:bg-[#6EE7B7] disabled:opacity-60 whitespace-nowrap"
        >
          <Download className="h-4 w-4" />
          {isExporting ? 'Preparing ZIP...' : 'Download Android Project'}
        </button>
      </section>

      {/* CI Pipeline Overview */}
      <section className="space-y-4">
        <div className="flex items-baseline justify-between gap-4">
          <h2 className="text-xl font-semibold tracking-tight text-[#F1F5F9]">
            GitHub Actions Pipeline
          </h2>
          <button
            type="button"
            onClick={() => onInspectFile('.github/workflows/android-apk.yml')}
            className="inline-flex items-center gap-1 text-xs font-medium text-[#34D399] hover:text-[#6EE7B7]"
          >
            Inspect android-apk.yml
            <ArrowUpRight className="h-3.5 w-3.5" />
          </button>
        </div>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
          {PIPELINE_STEPS.map((step) => (
            <div key={step.index} className="border-t border-[#252C33] pt-4">
              <p className="font-mono-jetbrains text-xs text-[#34D399] tabular-nums">{step.index}</p>
              <h3 className="mt-1.5 text-sm font-semibold text-[#F1F5F9]">{step.title}</h3>
              <p className="mt-1.5 text-[13px] leading-relaxed text-[#94A3B8]">{step.detail}</p>
            </div>
          ))}
        </div>
      </section>

      {/* Download APK Instructions */}
      <section className="grid grid-cols-1 gap-8 border-t border-[#1E2429] pt-8 md:grid-cols-2">
        <div className="space-y-4">
          <h2 className="text-xl font-semibold tracking-tight text-[#F1F5F9]">
            Download APK from GitHub Actions
          </h2>
          <ol className="space-y-3 text-sm leading-relaxed text-[#CBD5E1]">
            <li>
              <span className="font-mono-jetbrains mr-2 text-xs text-[#34D399]">1.</span>
              Extract the downloaded ZIP and push its contents to a GitHub repository so{' '}
              <span className="font-mono-jetbrains text-xs text-[#E2E8F0]">
                .github/workflows/android-apk.yml
              </span>{' '}
              lives at the repository root.
            </li>
            <li>
              <span className="font-mono-jetbrains mr-2 text-xs text-[#34D399]">2.</span>
              Open the repository on GitHub and click the <strong className="text-[#F1F5F9]">Actions</strong> tab.
            </li>
            <li>
              <span className="font-mono-jetbrains mr-2 text-xs text-[#34D399]">3.</span>
              Wait for <strong className="text-[#F1F5F9]">Build KARAL TERMINAL OS APK</strong> to finish on <span className="font-mono-jetbrains text-xs text-[#E2E8F0]">main</span>, <span className="font-mono-jetbrains text-xs text-[#E2E8F0]">master</span>, or trigger it manually with <strong className="text-[#F1F5F9]">Run workflow</strong>.
            </li>
            <li>
              <span className="font-mono-jetbrains mr-2 text-xs text-[#34D399]">4.</span>
              Scroll to <strong className="text-[#F1F5F9]">Artifacts</strong> and download{' '}
              <span className="font-mono-jetbrains text-xs text-[#E2E8F0]">
                karal-terminal-os-debug-apk
              </span>
              . Extract the APK and install it on your Android device.
            </li>
            <li>
              <span className="font-mono-jetbrains mr-2 text-xs text-[#34D399]">5.</span>
              Set it as default launcher via Android <strong className="text-[#F1F5F9]">Settings → Apps → Default apps → Home app</strong>.
            </li>
          </ol>
        </div>

        <div className="space-y-4">
          <h2 className="text-xl font-semibold tracking-tight text-[#F1F5F9]">
            Optional Release Signing Secrets
          </h2>
          <p className="text-sm text-[#94A3B8]">
            Debug APKs build without any secrets. Add these four secrets under GitHub <strong className="text-[#E2E8F0]">Settings → Secrets and variables → Actions</strong> to also generate a signed release APK:
          </p>
          <div className="divide-y divide-[#1E2429] border-y border-[#1E2429]">
            {SIGNING_SECRETS.map((secret) => (
              <div key={secret.name} className="py-2.5">
                <p className="font-mono-jetbrains text-xs font-medium text-[#E2E8F0]">
                  {secret.name}
                </p>
                <p className="mt-0.5 text-xs text-[#94A3B8]">{secret.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Quality Assurance Checklist */}
      <section className="space-y-4 border-t border-[#1E2429] pt-8">
        <h2 className="text-xl font-semibold tracking-tight text-[#F1F5F9]">
          Architecture & Compatibility Checklist
        </h2>
        <div className="divide-y divide-[#1E2429] border-y border-[#1E2429]">
          {ANDROID_QA_CHECKS.map((check) => (
            <div
              key={check.id}
              className="flex flex-col justify-between gap-3 py-4 sm:flex-row sm:items-center"
            >
              <div className="flex items-start gap-3">
                <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-[#34D399]" />
                <div>
                  <h3 className="text-sm font-medium text-[#F1F5F9]">{check.title}</h3>
                  <p className="mt-0.5 text-xs text-[#94A3B8]">{check.detail}</p>
                </div>
              </div>
              <button
                type="button"
                onClick={() => onInspectFile(check.filePath)}
                className="inline-flex shrink-0 items-center gap-1 self-start text-xs font-medium text-[#CBD5E1] hover:text-[#34D399] sm:self-center whitespace-nowrap"
              >
                View file
                <ArrowUpRight className="h-3.5 w-3.5" />
              </button>
            </div>
          ))}
        </div>
      </section>

      {/* Troubleshooting */}
      <section className="space-y-4 border-t border-[#1E2429] pt-8 pb-6">
        <h2 className="text-xl font-semibold tracking-tight text-[#F1F5F9]">Troubleshooting</h2>
        <div className="grid grid-cols-1 gap-6 md:grid-cols-3">
          <div>
            <h3 className="text-sm font-semibold text-[#F1F5F9]">SDK 36 Not Found Locally</h3>
            <p className="mt-1.5 text-xs leading-relaxed text-[#94A3B8]">
              In Android Studio SDK Manager, install Android 16 (API 36) and Build Tools 36.0.0, then re-run Gradle sync.
            </p>
          </div>
          <div>
            <h3 className="text-sm font-semibold text-[#F1F5F9]">Notifications Empty</h3>
            <p className="mt-1.5 text-xs leading-relaxed text-[#94A3B8]">
              Open the Notifications tab inside the launcher, tap Open Notification Access Settings, and grant permission to KARAL Terminal Notifications.
            </p>
          </div>
          <div>
            <h3 className="text-sm font-semibold text-[#F1F5F9]">APK Won't Overwrite</h3>
            <p className="mt-1.5 text-xs leading-relaxed text-[#94A3B8]">
              Android rejects updates signed with a different keystore. Uninstall any older debug build before installing a fresh CI artifact.
            </p>
          </div>
        </div>
      </section>
    </div>
  );
}
