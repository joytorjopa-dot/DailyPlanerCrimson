// Текстовые файлы Android-проекта (папка /android) подгружаются как текст прямо во время сборки.
const raw = import.meta.glob(
  ['../../android/**/*', '!../../android/**/*.webp', '!../../android/**/*.png'],
  {
    query: '?raw',
    import: 'default',
    eager: true,
  },
) as Record<string, string>;

// Бинарные ассеты (иконки .webp / .png) — как URL: как текст их грузить нельзя, данные портятся.
const binaryRaw = import.meta.glob(['../../android/**/*.webp', '../../android/**/*.png'], {
  query: '?url',
  import: 'default',
  eager: true,
}) as Record<string, string>;

export interface ProjectFile {
  path: string;
  name: string;
  ext: string;
  content: string;
  lines: number;
  /** Для бинарных файлов: URL/data-URL ассета (в сборке инлайнится vite-plugin-singlefile). */
  binaryUrl?: string;
}

export const files: ProjectFile[] = [
  ...Object.entries(raw).map(([key, content]) => {
    const path = key.replace(/^(?:\.\.\/)+android\//, '');
    const name = path.split('/').pop() ?? path;
    const ext = name.includes('.') ? name.split('.').pop()!.toLowerCase() : '';
    return { path, name, ext, content, lines: content.split('\n').length };
  }),
  ...Object.entries(binaryRaw).map(([key, url]) => {
    const path = key.replace(/^(?:\.\.\/)+android\//, '');
    const name = path.split('/').pop() ?? path;
    const ext = name.includes('.') ? name.split('.').pop()!.toLowerCase() : '';
    return { path, name, ext, content: '', lines: 0, binaryUrl: url };
  }),
].sort((a, b) => a.path.localeCompare(b.path));

export const fileByPath = (path: string) => files.find((f) => f.path === path);

/** Номер строки (с 1), в которой найден шаблон. Нужен, чтобы инструкции всегда указывали точные строки. */
export function findLine(path: string, pattern: RegExp): number {
  const file = fileByPath(path);
  if (!file) return 1;
  const idx = file.content.split('\n').findIndex((l) => pattern.test(l));
  return idx >= 0 ? idx + 1 : 1;
}

export interface TreeNode {
  name: string;
  path: string;
  file?: ProjectFile;
  children?: TreeNode[];
}

/** Дерево папок; цепочки из одной вложенной папки схлопываются (java/com/example/planner). */
export function buildTree(list: ProjectFile[]): TreeNode[] {
  const root: TreeNode = { name: '', path: '', children: [] };
  for (const f of list) {
    const parts = f.path.split('/');
    let node = root;
    parts.forEach((part, i) => {
      const isFile = i === parts.length - 1;
      const childPath = parts.slice(0, i + 1).join('/');
      let child = node.children!.find((c) => c.name === part);
      if (!child) {
        child = isFile ? { name: part, path: childPath, file: f } : { name: part, path: childPath, children: [] };
        node = child;
      }
    });
  }
  const compress = (n: TreeNode): TreeNode => {
    if (!n.children) return n;
    n.children = n.children.map(compress);
    n.children.sort((a, b) => Number(!!b.children) - Number(!!a.children) || a.name.localeCompare(b.name));
    if (n.name && n.children.length === 1 && n.children[0].children) {
      const only = n.children[0];
      return { name: `${n.name}/${only.name}`, path: only.path, children: only.children };
    }
    return n;
  };
  return compress(root).children!;
}

/** Байты бинарного ассета для ZIP: data-URL декодируем сразу, обычный URL качаем fetch'ем. */
export async function assetToBytes(url: string): Promise<Uint8Array> {
  const res = await fetch(url);
  if (!res.ok) throw new Error(`Не удалось загрузить ${url}`);
  return new Uint8Array(await res.arrayBuffer());
}
