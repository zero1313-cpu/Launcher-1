import { useMemo, useState } from 'react';
import { Check, Copy, FileCode, Search } from 'lucide-react';
import type { ProjectFileEntry } from '../utils/projectFiles';

interface SourceExplorerProps {
  files: ProjectFileEntry[];
  selectedPath: string;
  onSelectPath: (path: string) => void;
}

const KEY_FILE_SHORTCUTS = [
  '.github/workflows/android-apk.yml',
  'app/src/main/AndroidManifest.xml',
  'app/build.gradle.kts',
  'app/src/main/java/com/karal/terminalos/MainActivity.kt',
  'app/src/main/java/com/karal/terminalos/ui/LauncherViewModel.kt',
];

function shortGroupName(path: string): string {
  if (path.startsWith('.github/')) return 'GitHub Actions';
  if (path.startsWith('app/src/main/java/')) return 'Kotlin Source';
  if (path === 'app/src/main/AndroidManifest.xml' || path.startsWith('app/src/main/res/')) {
    return 'Manifest & Resources';
  }
  if (path.startsWith('app/src/test/')) return 'Unit Tests';
  if (path.startsWith('gradle/') || path.endsWith('.kts') || path.endsWith('.properties') || path.endsWith('.pro')) {
    return 'Gradle & Build';
  }
  return 'Root Files';
}

function displayFileLabel(path: string): string {
  if (path.startsWith('app/') && !path.startsWith('app/src/')) {
    return path;
  }
  if (path.startsWith('gradle/')) {
    return path;
  }
  return path.split('/').pop() ?? path;
}

export function SourceExplorer({ files, selectedPath, onSelectPath }: SourceExplorerProps) {
  const [filterText, setFilterText] = useState('');
  const [copied, setCopied] = useState(false);

  const selectedFile = useMemo(
    () => files.find((f) => f.path === selectedPath) ?? files[0],
    [files, selectedPath]
  );

  const groupedFiles = useMemo(() => {
    const q = filterText.trim().toLowerCase();
    const visible = q ? files.filter((f) => f.path.toLowerCase().includes(q)) : files;
    const groups = new Map<string, ProjectFileEntry[]>();
    const order = [
      'GitHub Actions',
      'Root Files',
      'Gradle & Build',
      'Manifest & Resources',
      'Kotlin Source',
      'Unit Tests',
    ];
    order.forEach((name) => groups.set(name, []));
    visible.forEach((f) => {
      const name = shortGroupName(f.path);
      const list = groups.get(name) ?? [];
      list.push(f);
      groups.set(name, list);
    });
    return Array.from(groups.entries()).filter(([, list]) => list.length > 0);
  }, [files, filterText]);

  const handleCopy = async () => {
    if (!selectedFile) return;
    try {
      await navigator.clipboard.writeText(selectedFile.content);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      setCopied(false);
    }
  };

  return (
    <div className="mx-auto flex w-full max-w-[1360px] flex-col gap-5 px-4 py-6 sm:px-6">
      <div className="flex flex-wrap items-end justify-between gap-4 border-b border-[#1E2429] pb-4">
        <div>
          <h1 className="text-2xl font-semibold tracking-tight text-[#F1F5F9]">
            Android Studio Source Explorer
          </h1>
          <p className="mt-1 text-sm text-[#94A3B8]">
            {files.length} complete project files · Kotlin · Jetpack Compose · Gradle 8.11.1 · API 36
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          {KEY_FILE_SHORTCUTS.map((p) => {
            const label = p.split('/').pop() ?? p;
            const active = selectedFile?.path === p;
            return (
              <button
                key={p}
                type="button"
                onClick={() => onSelectPath(p)}
                className={`whitespace-nowrap rounded-md border px-2.5 py-1.5 text-xs font-medium transition-colors ${
                  active
                    ? 'border-[#34D399]/60 bg-[#34D399]/10 text-[#6EE7B7]'
                    : 'border-[#252C33] bg-[#111518] text-[#94A3B8] hover:text-[#E2E8F0]'
                }`}
              >
                {label}
              </button>
            );
          })}
        </div>
      </div>

      <div className="grid grid-cols-1 gap-5 lg:grid-cols-[310px_minmax(0,1fr)]">
        {/* File Tree */}
        <aside className="flex max-h-[680px] flex-col rounded-lg border border-[#1E2429] bg-[#0E1215]">
          <div className="border-b border-[#1E2429] p-3">
            <div className="flex items-center gap-2 rounded-md border border-[#252C33] bg-[#0A0C0E] px-2.5">
              <Search className="h-3.5 w-3.5 shrink-0 text-[#64748B]" />
              <input
                type="text"
                value={filterText}
                onChange={(e) => setFilterText(e.target.value)}
                placeholder="Filter files..."
                aria-label="Filter Android project files"
                className="min-h-[36px] w-full bg-transparent text-xs text-[#E2E8F0] outline-none placeholder:text-[#64748B]"
              />
            </div>
          </div>

          <div className="karal-scroll flex-1 overflow-y-auto p-2">
            {groupedFiles.length === 0 ? (
              <p className="px-2 py-6 text-center text-xs text-[#64748B]">
                No files match "{filterText}".
              </p>
            ) : (
              groupedFiles.map(([group, groupFiles]) => (
                <div key={group} className="mb-3">
                  <div className="px-2 pb-1 text-[11px] font-semibold text-[#64748B]">
                    {group} · {groupFiles.length}
                  </div>
                  <div className="space-y-0.5">
                    {groupFiles.map((file) => {
                      const active = selectedFile?.path === file.path;
                      const label = displayFileLabel(file.path);
                      return (
                        <button
                          key={file.path}
                          type="button"
                          onClick={() => onSelectPath(file.path)}
                          className={`flex w-full items-center gap-2 rounded-md px-2 py-1.5 text-left text-xs transition-colors ${
                            active
                              ? 'bg-[#34D399]/12 text-[#6EE7B7]'
                              : 'text-[#CBD5E1] hover:bg-[#161C21]'
                          }`}
                          title={file.path}
                        >
                          <FileCode className="h-3.5 w-3.5 shrink-0 opacity-70" />
                          <span className="truncate font-mono-jetbrains">{label}</span>
                        </button>
                      );
                    })}
                  </div>
                </div>
              ))
            )}
          </div>
        </aside>

        {/* Code Viewer */}
        <section className="flex max-h-[680px] min-w-0 flex-col overflow-hidden rounded-lg border border-[#1E2429] bg-[#0E1215]">
          {selectedFile && (
            <>
              <div className="flex flex-wrap items-center justify-between gap-3 border-b border-[#1E2429] bg-[#111518] px-4 py-3">
                <div className="min-w-0">
                  <p className="truncate font-mono-jetbrains text-xs font-medium text-[#E2E8F0]">
                    {selectedFile.path}
                  </p>
                  <p className="mt-0.5 text-[11px] text-[#64748B] tabular-nums">
                    {selectedFile.lineCount} lines · {(selectedFile.sizeBytes / 1024).toFixed(1)} KB ·{' '}
                    {selectedFile.language}
                  </p>
                </div>
                <button
                  type="button"
                  onClick={handleCopy}
                  className="inline-flex min-h-[36px] shrink-0 items-center gap-1.5 rounded-md border border-[#252C33] bg-[#0A0C0E] px-3 text-xs font-medium text-[#E2E8F0] transition-colors hover:border-[#34D399]/60 hover:text-[#6EE7B7]"
                >
                  {copied ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
                  {copied ? 'Copied' : 'Copy File'}
                </button>
              </div>

              <div className="karal-scroll flex-1 overflow-auto bg-[#080A0C] p-4">
                <pre className="font-mono-jetbrains text-[12px] leading-[1.65] text-[#CBD5E1]">
                  <code>
                    {selectedFile.content.split('\n').map((line, i) => (
                      <div key={i} className="flex">
                        <span className="mr-4 inline-block w-9 shrink-0 select-none text-right text-[#475569] tabular-nums">
                          {i + 1}
                        </span>
                        <span className="whitespace-pre">{line || ' '}</span>
                      </div>
                    ))}
                  </code>
                </pre>
              </div>
            </>
          )}
        </section>
      </div>
    </div>
  );
}
