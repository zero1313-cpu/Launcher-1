import JSZip from 'jszip';
import type { ProjectFileEntry } from './projectFiles';

export async function downloadAndroidProjectZip(
  files: ProjectFileEntry[],
  zipFilename = 'karal-terminal-os-android.zip'
): Promise<number> {
  const zip = new JSZip();
  files.forEach((file) => {
    zip.file(file.path, file.content);
  });

  const blob = await zip.generateAsync({
    type: 'blob',
    compression: 'DEFLATE',
    compressionOptions: { level: 6 },
  });

  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = zipFilename;
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  setTimeout(() => URL.revokeObjectURL(url), 1000);

  return blob.size;
}
