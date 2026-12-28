import { useEffect, useMemo, useRef, useState } from 'react';
import type { ProjectFile } from '../data/files';
import { blockCommentMap, highlightLine } from './highlight';

interface Props {
  file: ProjectFile;
  highlightLineNo?: number;
}

export function CodeViewer({ file, highlightLineNo }: Props) {
  const [copied, setCopied] = useState(false);
  const lines = useMemo(() => file.content.replace(/\n$/, '').split('\n'), [file]);
  const comments = useMemo(
    () => (file.ext === 'kt' || file.ext === 'kts' ? blockCommentMap(lines) : lines.map(() => false)),
    [file, lines],
  );
  const markRef = useRef<HTMLDivElement | null>(null);
  const scrollRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (highlightLineNo && markRef.current && scrollRef.current) {
      const box = scrollRef.current;
      const el = markRef.current;
      box.scrollTop = el.offsetTop - box.clientHeight / 2 + el.clientHeight / 2;
    } else if (scrollRef.current) {
      scrollRef.current.scrollTop = 0;
    }
  }, [file, highlightLineNo]);

  const copy = async () => {
    try {
      await navigator.clipboard.writeText(file.content);
    } catch {
      const ta = document.createElement('textarea');
      ta.value = file.content;
      document.body.appendChild(ta);
      ta.select();
      document.execCommand('copy');
      ta.remove();
    }
    setCopied(true);
    setTimeout(() => setCopied(false), 1600);
  };

  if (file.binaryUrl) {
    return (
      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-[#0F1B2A] shadow-sm">
        <div className="flex items-center justify-between gap-3 border-b border-white/10 bg-[#13243A] px-4 py-2.5">
          <div className="min-w-0">
            <p className="truncate font-mono text-[13px] text-sky-200">{file.path}</p>
            <p className="text-[11px] text-slate-400">бинарный файл (иконка)</p>
          </div>
        </div>
        <div className="flex flex-col items-center gap-4 px-4 py-10">
          <img
            src={file.binaryUrl}
            alt={file.name}
            className="max-h-44 rounded-xl border border-white/10 bg-white/5 p-2"
          />
          <p className="text-center text-xs text-slate-400">
            Бинарный файл — доступен в ZIP‑проекте и на вкладке файлов GitHub.
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="overflow-hidden rounded-2xl border border-slate-200 bg-[#0F1B2A] shadow-sm">
      <div className="flex items-center justify-between gap-3 border-b border-white/10 bg-[#13243A] px-4 py-2.5">
        <div className="min-w-0">
          <p className="truncate font-mono text-[13px] text-sky-200">{file.path}</p>
          <p className="text-[11px] text-slate-400">{file.lines} строк</p>
        </div>
        <button
          onClick={copy}
          className="shrink-0 rounded-lg bg-white/10 px-3 py-1.5 text-xs font-medium text-white transition hover:bg-white/20"
        >
          {copied ? 'Скопировано ✓' : 'Копировать'}
        </button>
      </div>
      <div ref={scrollRef} className="relative max-h-[72vh] overflow-auto py-3">
        <div className="min-w-max font-mono text-[12.5px] leading-[1.65] text-slate-200">
          {lines.map((line, i) => {
            const no = i + 1;
            const marked = no === highlightLineNo;
            return (
              <div
                key={no}
                ref={marked ? markRef : undefined}
                className={`flex ${marked ? 'bg-amber-400/20 ring-1 ring-inset ring-amber-300/50' : ''}`}
              >
                <span className="sticky left-0 w-12 shrink-0 select-none bg-[#0F1B2A] pr-3 text-right text-slate-600">
                  {no}
                </span>
                <span className="whitespace-pre pr-6">{highlightLine(line, file.ext, comments[i]) || ' '}</span>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}
