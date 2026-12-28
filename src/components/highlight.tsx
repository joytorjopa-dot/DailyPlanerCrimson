import type { ReactNode } from 'react';

const KEYWORDS = [
  'package', 'import', 'class', 'object', 'interface', 'fun', 'val', 'var', 'return', 'if', 'else', 'when',
  'for', 'while', 'in', 'is', 'as', 'by', 'override', 'private', 'public', 'internal', 'protected', 'data',
  'enum', 'sealed', 'suspend', 'companion', 'const', 'lateinit', 'null', 'true', 'false', 'this', 'super',
  'try', 'catch', 'finally', 'throw', 'abstract', 'open', 'init', 'constructor', 'plugins', 'dependencies',
  'implementation', 'android', 'ksp',
];

const KT = new RegExp(
  `(\\/\\/.*$)|("(?:[^"\\\\]|\\\\.)*")|(@\\w+)|\\b(${KEYWORDS.join('|')})\\b|\\b(\\d[\\d_.]*[fFLdp]*)\\b`,
  'g',
);
const XML = /(<!--.*?-->)|("[^"]*")|(<\/?[\w.:-]+)/g;

const cls = ['text-slate-500 italic', 'text-emerald-300', 'text-amber-300', 'text-sky-300', 'text-orange-300'];
const xmlCls = ['text-slate-500 italic', 'text-emerald-300', 'text-sky-300'];

function tokenize(line: string, re: RegExp, classes: string[]): ReactNode[] {
  const out: ReactNode[] = [];
  let last = 0;
  for (const m of line.matchAll(re)) {
    const idx = m.index ?? 0;
    if (idx > last) out.push(line.slice(last, idx));
    const group = m.slice(1).findIndex((g) => g !== undefined);
    out.push(
      <span key={idx} className={classes[group]}>
        {m[0]}
      </span>,
    );
    last = idx + m[0].length;
  }
  if (last < line.length) out.push(line.slice(last));
  return out;
}

export function highlightLine(line: string, ext: string, inBlockComment: boolean): ReactNode {
  if (ext === 'kt' || ext === 'kts') {
    const t = line.trim();
    if (inBlockComment || t.startsWith('/*') || t.startsWith('*')) {
      return <span className="text-slate-500 italic">{line}</span>;
    }
    return tokenize(line, KT, cls);
  }
  if (ext === 'xml') return tokenize(line, XML, xmlCls);
  return line;
}

/** Для Kotlin: определяет, какие строки находятся внутри блочного комментария. */
export function blockCommentMap(lines: string[]): boolean[] {
  let inside = false;
  return lines.map((l) => {
    const start = l.includes('/*');
    const end = l.includes('*/');
    const result = inside || start;
    if (start && !end) inside = true;
    if (end) inside = false;
    return result;
  });
}
