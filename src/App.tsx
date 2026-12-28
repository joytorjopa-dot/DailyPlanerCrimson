import { useMemo, useState } from 'react';
import JSZip from 'jszip';
import { assetToBytes, buildTree, fileByPath, files } from './data/files';
import { FileTree } from './components/FileTree';
import { CodeViewer } from './components/CodeViewer';
import { Instructions } from './components/Instructions';
import { Overview } from './components/Overview';

type Tab = 'files' | 'guide' | 'overview';

const tabs: { id: Tab; label: string }[] = [
  { id: 'files', label: 'Файлы проекта' },
  { id: 'guide', label: 'Инструкция' },
  { id: 'overview', label: 'Обзор' },
];

const DEFAULT_FILE = 'app/src/main/AndroidManifest.xml';

export default function App() {
  const [tab, setTab] = useState<Tab>('files');
  const [selected, setSelected] = useState(DEFAULT_FILE);
  const [line, setLine] = useState<number | undefined>(undefined);
  const [zipping, setZipping] = useState(false);

  const tree = useMemo(() => buildTree(files), []);
  const current = fileByPath(selected) ?? files[0];
  const totalLines = useMemo(() => files.reduce((s, f) => s + f.lines, 0), []);
  const ktCount = files.filter((f) => f.ext === 'kt').length;

  const open = (path: string, ln?: number) => {
    setSelected(path);
    setLine(ln);
    setTab('files');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const downloadZip = async () => {
    setZipping(true);
    try {
      const zip = new JSZip();
      for (const f of files) {
        if (f.binaryUrl) {
          zip.file(`DailyPlanner/${f.path}`, await assetToBytes(f.binaryUrl));
        } else {
          zip.file(`DailyPlanner/${f.path}`, f.content);
        }
      }
      const blob = await zip.generateAsync({ type: 'blob' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = 'DailyPlanner-android.zip';
      a.click();
      setTimeout(() => URL.revokeObjectURL(url), 2000);
    } finally {
      setZipping(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#F4F7FB] text-slate-800">
      <header className="bg-gradient-to-br from-[#2B5B84] to-[#3a76a8] text-white">
        <div className="mx-auto max-w-7xl px-4 pb-10 pt-8 sm:px-6">
          <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
            <div className="max-w-2xl">
              <div className="mb-3 flex flex-wrap gap-2">
                {['Kotlin', 'Jetpack Compose', 'Material 3', 'Room', 'AlarmManager', '100% офлайн'].map((b) => (
                  <span key={b} className="rounded-full bg-white/15 px-3 py-1 text-xs font-medium backdrop-blur">
                    {b}
                  </span>
                ))}
              </div>
              <h1 className="text-3xl font-bold tracking-tight sm:text-4xl">Планировщик задач для Android</h1>
              <p className="mt-3 text-[15px] leading-relaxed text-sky-100">
                Полный исходный код нативного приложения: ежедневный планировщик с категориями, историей и
                локальными напоминаниями, которые срабатывают даже в режиме Doze и после перезагрузки.
              </p>
            </div>
            <div className="flex flex-col items-start gap-3 lg:items-end">
              <button
                onClick={downloadZip}
                disabled={zipping}
                className="rounded-2xl bg-white px-6 py-3 text-sm font-semibold text-[#2B5B84] shadow-lg shadow-black/10 transition hover:-translate-y-0.5 hover:bg-sky-50 disabled:opacity-60"
              >
                {zipping ? 'Собираю архив…' : '⬇ Скачать ZIP проекта'}
              </button>
              <p className="text-xs text-sky-100/90">
                {files.length} файлов · {ktCount} Kotlin-файлов · {totalLines.toLocaleString('ru-RU')} строк
              </p>
            </div>
          </div>
        </div>
      </header>

      <div className="sticky top-0 z-20 border-b border-slate-200 bg-white/90 backdrop-blur">
        <div className="mx-auto flex max-w-7xl gap-1 overflow-x-auto px-4 sm:px-6">
          {tabs.map((t) => (
            <button
              key={t.id}
              onClick={() => setTab(t.id)}
              className={`whitespace-nowrap border-b-2 px-4 py-3.5 text-sm font-medium transition ${
                tab === t.id
                  ? 'border-[#2B5B84] text-[#2B5B84]'
                  : 'border-transparent text-slate-500 hover:text-slate-800'
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>
      </div>

      <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6">
        {tab === 'files' && (
          <div className="grid gap-5 lg:grid-cols-[300px_minmax(0,1fr)]">
            <aside className="max-h-[40vh] overflow-auto rounded-2xl border border-slate-200 bg-white p-2 shadow-sm lg:sticky lg:top-16 lg:max-h-[80vh]">
              <p className="px-3 pb-2 pt-2 text-[11px] font-semibold uppercase tracking-wider text-slate-400">
                DailyPlanner/
              </p>
              <FileTree
                nodes={tree}
                selected={selected}
                onSelect={(p) => {
                  setSelected(p);
                  setLine(undefined);
                }}
              />
            </aside>
            <section className="min-w-0">
              <CodeViewer file={current} highlightLineNo={line} />
            </section>
          </div>
        )}

        {tab === 'guide' && (
          <div className="mx-auto max-w-3xl">
            <Instructions onOpen={open} />
          </div>
        )}

        {tab === 'overview' && <Overview onOpen={open} />}
      </main>

      <footer className="mx-auto max-w-7xl px-4 pb-10 pt-4 text-center text-xs text-slate-400 sm:px-6">
        Все данные приложения хранятся только на устройстве · нет сетевых разрешений
      </footer>
    </div>
  );
}
