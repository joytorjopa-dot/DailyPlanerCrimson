import type { ReactNode } from 'react';
import { findLine } from '../data/files';

interface Props {
  onOpen: (path: string, line?: number) => void;
}

const STRINGS = 'app/src/main/res/values/strings.xml';
const SETTINGS = 'settings.gradle.kts';
const APP_GRADLE = 'app/build.gradle.kts';
const FOREGROUND = 'app/src/main/res/drawable/ic_launcher_foreground.xml';
const BACKGROUND = 'app/src/main/res/drawable/ic_launcher_background.xml';
const MONO = 'app/src/main/res/drawable/ic_launcher_monochrome.xml';
const NOTIF = 'app/src/main/res/drawable/ic_notification.xml';
const COLOR_KT = 'app/src/main/java/com/example/planner/ui/theme/Color.kt';
const COLORS_XML = 'app/src/main/res/values/colors.xml';

function Card({ n, title, children }: { n: number; title: string; children: ReactNode }) {
  return (
    <section className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm sm:p-7">
      <div className="mb-4 flex items-center gap-3">
        <span className="flex h-9 w-9 items-center justify-center rounded-full bg-[#2B5B84] text-sm font-bold text-white">
          {n}
        </span>
        <h3 className="text-xl font-semibold text-slate-900">{title}</h3>
      </div>
      <div className="space-y-4 text-[15px] leading-relaxed text-slate-600">{children}</div>
    </section>
  );
}

function Code({ children }: { children: string }) {
  return (
    <pre className="overflow-x-auto rounded-xl bg-[#0F1B2A] p-4 font-mono text-[12.5px] leading-relaxed text-sky-100">
      {children}
    </pre>
  );
}

function Loc({
  path,
  line,
  onOpen,
  children,
}: {
  path: string;
  line: number;
  onOpen: Props['onOpen'];
  children?: ReactNode;
}) {
  return (
    <button
      onClick={() => onOpen(path, line)}
      className="group inline-flex max-w-full flex-wrap items-center gap-x-2 gap-y-1 rounded-xl border border-[#DCE9F7] bg-[#F4F7FB] px-3 py-2 text-left transition hover:border-[#4A90E2] hover:bg-[#EAF2FC]"
    >
      <code className="break-all font-mono text-[12.5px] text-[#2B5B84]">{path}</code>
      <span className="rounded-md bg-[#2B5B84] px-1.5 py-0.5 text-[11px] font-semibold text-white">
        строка {line}
      </span>
      {children && <span className="text-xs text-slate-500">{children}</span>}
      <span className="text-xs text-[#4A90E2] opacity-0 transition group-hover:opacity-100">открыть →</span>
    </button>
  );
}

export function Instructions({ onOpen }: Props) {
  const nameLine = findLine(STRINGS, /name="app_name"/);
  const rootLine = findLine(SETTINGS, /rootProject\.name/);
  const idLine = findLine(APP_GRADLE, /applicationId/);
  const fgLine = findLine(FOREGROUND, /<vector/);
  const bgLine = findLine(BACKGROUND, /<solid/);
  const monoLine = findLine(MONO, /<vector/);
  const notifLine = findLine(NOTIF, /<vector/);
  const activeLine = findLine(COLOR_KT, /^val ActivePalette/);
  const blueLine = findLine(COLOR_KT, /^val BluePalette/);
  const crimsonLine = findLine(COLOR_KT, /^val CrimsonPalette/);
  const lb = findLine(COLORS_XML, /<color name="launcher_background"/);
  const la = findLine(COLORS_XML, /<color name="launcher_accent"/);
  const wb = findLine(COLORS_XML, /<color name="window_bg"/);

  return (
    <div className="space-y-6">
      <Card n={1} title="Как поменять название приложения">
        <p>
          Название на экране телефона, в списке приложений и в настройках берётся из одной строки ресурсов. В
          манифесте оно подключено через <code className="rounded bg-slate-100 px-1">@string/app_name</code>.
        </p>
        <Loc path={STRINGS} line={nameLine} onOpen={onOpen} />
        <Code>{`<string name="app_name">Планировщик</string>   <!-- ← впишите своё название -->`}</Code>
        <p className="text-sm text-slate-500">Дополнительно (по желанию):</p>
        <ul className="list-disc space-y-2 pl-5 text-sm">
          <li>
            Имя проекта в Android Studio (не влияет на телефон):
            <div className="mt-1.5">
              <Loc path={SETTINGS} line={rootLine} onOpen={onOpen} />
            </div>
          </li>
          <li>
            Идентификатор пакета для публикации в Google Play (<code>applicationId</code>):
            <div className="mt-1.5">
              <Loc path={APP_GRADLE} line={idLine} onOpen={onOpen} />
            </div>
          </li>
        </ul>
      </Card>

      <Card n={2} title="Как заменить иконку приложения">
        <p className="font-medium text-slate-800">Способ A — самый простой (через Android Studio)</p>
        <ol className="list-decimal space-y-1 pl-5">
          <li>
            Правый клик по папке <code className="rounded bg-slate-100 px-1">app/src/main/res</code> →{' '}
            <b>New → Image Asset</b>.
          </li>
          <li>
            Тип: <b>Launcher Icons (Adaptive and Legacy)</b>, в поле Path выберите свою картинку (PNG / SVG).
          </li>
          <li>
            Подберите масштаб и цвет фона → <b>Next → Finish</b>. Studio сама создаст все размеры и заменит
            файлы иконки.
          </li>
        </ol>
        <p className="font-medium text-slate-800">Способ B — вручную заменить файлы</p>
        <div className="flex flex-col items-start gap-2">
          <Loc path={FOREGROUND} line={fgLine} onOpen={onOpen}>
            передний план (ваш рисунок, холст 108×108dp)
          </Loc>
          <Loc path={BACKGROUND} line={bgLine} onOpen={onOpen}>
            фон иконки (цвет из colors.xml)
          </Loc>
          <Loc path={MONO} line={monoLine} onOpen={onOpen}>
            монохромная версия для Android 13+
          </Loc>
          <Loc path={NOTIF} line={notifLine} onOpen={onOpen}>
            маленькая иконка в уведомлении (только белый силуэт)
          </Loc>
        </div>
        <p className="text-sm text-slate-500">
          Файл иконки в манифесте подключён строками{' '}
          <code>android:icon="@mipmap/ic_launcher"</code> и{' '}
          <code>android:roundIcon="@mipmap/ic_launcher_round"</code> — имена менять не нужно, просто замените
          содержимое.
        </p>
      </Card>

      <Card n={3} title="Как переключить тему с синей на красную (бордовую)">
        <p>
          Все цвета интерфейса собраны в <code className="rounded bg-slate-100 px-1">Color.kt</code>. Там есть
          две готовые палитры — достаточно поменять одну строку:
        </p>
        <Loc path={COLOR_KT} line={activeLine} onOpen={onOpen}>
          переключатель темы
        </Loc>
        <Code>{`val ActivePalette: PlannerPalette = BluePalette       // было — синяя
val ActivePalette: PlannerPalette = CrimsonPalette    // стало — бордовая`}</Code>
        <div className="flex flex-wrap gap-2">
          <Loc path={COLOR_KT} line={blueLine} onOpen={onOpen}>
            BluePalette
          </Loc>
          <Loc path={COLOR_KT} line={crimsonLine} onOpen={onOpen}>
            CrimsonPalette (можно править оттенки)
          </Loc>
        </div>
        <p>
          Чтобы заодно перекрасились фон иконки приложения и сплэш-экран, поменяйте три значения в системных
          ресурсах:
        </p>
        <div className="flex flex-col items-start gap-2">
          <Loc path={COLORS_XML} line={lb} onOpen={onOpen} />
          <Loc path={COLORS_XML} line={la} onOpen={onOpen} />
          <Loc path={COLORS_XML} line={wb} onOpen={onOpen} />
        </div>
        <Code>{`<color name="launcher_background">#8E3B46</color>
<color name="launcher_accent">#C0616B</color>
<color name="window_bg">#FBF5F5</color>`}</Code>
        <p className="text-sm text-slate-500">
          Свою палитру можно сделать копированием <code>BluePalette</code>: поменяйте 11 цветов и укажите её в{' '}
          <code>ActivePalette</code>. Пастельные цвета категорий (<code>CategoryColors</code>) нейтральны и
          подходят к обеим темам.
        </p>
      </Card>

      <Card n={4} title="Как собрать и запустить">
        <ol className="list-decimal space-y-1 pl-5">
          <li>
            Скачайте проект кнопкой <b>«Скачать ZIP»</b> сверху и распакуйте.
          </li>
          <li>
            Android Studio <b>Ladybug (2024.2.1)</b> или новее, JDK 17 → <b>File → Open</b> → папка{' '}
            <code>DailyPlanner</code>.
          </li>
          <li>
            Дождитесь Gradle Sync (если нужен <code>gradlew</code>:{' '}
            <code>gradle wrapper --gradle-version 8.9</code>).
          </li>
          <li>
            Запустите на устройстве/эмуляторе с Android 8.0+ (API 26). Для проверки напоминаний удобно нажать
            «Проверить уведомление» на вкладке «Настройки».
          </li>
        </ol>
      </Card>
    </div>
  );
}
