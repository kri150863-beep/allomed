export function getFileIconeByType(ext: string | null): string {
  switch (ext?.toLowerCase()) {
    // Images
    case "image":
      return "ti-photo";

    // Videos
    case "video":
      return "ti-video";

    // Audio
    case "audio":
      return "ti-headphones";

    // PDF
    case "pdf":
      return "ti-file-type-pdf";

    // Word
    case "word":
      return "ti-file-type-docx";

    // Excel
    case "excel":
      return "ti-file-type-xls";

    // PowerPoint
    case "presentation":
      return "ti-file-type-ppt";

    // Archives
    case "archive":
      return "ti-file-type-zip";

    // Code
    case "code":
      return "ti-code";

    // Text
    case "text":
      return "ti-file-type-txt";

    // Text
    case "file":
      return "ti-files";

    // Default
    default:
      return "ti-folder";
  }
}

export function humanReadableSize(bytes: number): string {
  if (bytes === 0) return '0 B';

  const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
  const i = Math.floor(Math.log(bytes) / Math.log(1024));
  const value = bytes / Math.pow(1024, i);

  return `${value.toFixed(1)} ${sizes[i]}`;
}

export function splitPathWithNames(path: string): { name: string; path: string }[] {
  const parts = path
    .split("/")
    .map(part => part.trim())
    .filter(part => part.length > 0);

  const result: { name: string; path: string; isLast: boolean }[] = [];

  let currentPath = "";

  for (let i = 0; i < parts.length; i++) {
    currentPath = i === 0 ? parts[i] : `${currentPath}/${parts[i]}`;
    result.push({ name: parts[i], path: currentPath, isLast: i === parts.length - 1 })
  }

  return result;
}

export function removeFirstSegment(path: string): string {
  const parts = path.split('/').filter(Boolean); // enlève les segments vides dus à des slashes en trop
  parts.shift(); // retire le premier élément
  return parts.join('/');
}

export function getUsagePercentage(size: number | bigint, totalSizeGb: number = 10): number {
  const sizeInBytes = typeof size === 'bigint' ? Number(size) : size;
  const totalSizeInBytes = totalSizeGb * 1024 ** 3; // 10 GB in bytes
  const percentage = (sizeInBytes / totalSizeInBytes) * 100;
  return Math.min(100, parseFloat(percentage.toFixed(2))); // cap at 100% and round to 2 decimals
}

