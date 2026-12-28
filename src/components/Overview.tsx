interface Props {
  onOpen: (path: string, line?: number) => void;
}

const P = 'app/src/main/java/com/example/planner/';

const features: { title: string; text: string; files: string[] }[] = [
  {
    title: 'Главный экран',
    text: 'Горизонтальный календарь (±365 дней) + выбор любой даты, прогресс дня, список задач, чекбокс с плавным зачёркиванием, FAB «+».',
    files: [P + 'ui/screens/HomeScreen.kt', P + 'ui/components/Components.kt', P + 'ui/components/TaskCard.kt'],
  },
  {
    title: 'Добавление и редактирование',
    text: 'Название, описание, дата, время, категория, несколько напоминаний, повтор (каждый день / неделю / по будням / выбранные дни).',
    files: [P + 'ui/screens/TaskEditScreen.kt'],
  },
  {
    title: 'Категории',
    text: 'Свои категории: название, иконка из 24 Material Icons и уникальный пастельный цвет бейджа.',
    files: [P + 'ui/screens/CategoriesScreen.kt', P + 'ui/CategoryIcons.kt', P + 'ui/theme/Color.kt'],
  },
  {
    title: 'История',
    text: 'Выполненные (и пропущенные за 60 дней) задачи, сгруппированные по датам. Отметку можно снять/поставить.',
    files: [P + 'ui/screens/HistoryScreen.kt', P + 'ui/PlannerViewModel.kt'],
  },
  {
    title: 'База данных Room',
    text: 'Таблицы categories, tasks, completions (выполнение хранится по паре «задача + день», поэтому повторяющиеся задачи отмечаются независимо).',
    files: [P + 'data/Entities.kt', P + 'data/Daos.kt', P + 'data/PlannerDatabase.kt', P + 'data/PlannerRepository.kt'],
  },
  {
    title: 'Будильники AlarmManager',
    text: 'setExactAndAllowWhileIdle (работает в Doze). На каждое смещение — один будильник на ближайшее срабатывание; после срабатывания ставится следующий.',
    files: [P + 'notifications/ReminderScheduler.kt', P + 'domain/TaskRules.kt'],
  },
  {
    title: 'Уведомления',
    text: 'Название, категория с иконкой (рисуется из ImageVector), кнопки «Выполнено» и «Отложить на 10 мин». Звук/вибрация — через 4 канала.',
    files: [
      P + 'notifications/NotificationHelper.kt',
      P + 'notifications/NotificationReceiver.kt',
      P + 'notifications/CategoryIconRenderer.kt',
    ],
  },
  {
    title: 'Перезагрузка телефона',
    text: 'BootReceiver заново ставит все будильники (также после смены времени, часового пояса и обновления приложения).',
    files: [P + 'notifications/BootReceiver.kt', 'app/src/main/AndroidManifest.xml'],
  },
  {
    title: 'Разрешения',
    text: 'POST_NOTIFICATIONS (Android 13+) и «Будильники и напоминания» (Android 12/12L) — с пояснительными диалогами и статусом в настройках.',
    files: [P + 'ui/Permissions.kt', P + 'ui/screens/SettingsScreen.kt'],
  },
  {
    title: 'Полный офлайн',
    text: 'В манифесте нет сетевых разрешений; INTERNET дополнительно «вырезается» через tools:node="remove".',
    files: ['app/src/main/AndroidManifest.xml'],
  },
];

const permissions = [
  ['POST_NOTIFICATIONS', 'Показ уведомлений на Android 13+. Запрашивается диалогом при первом запуске.'],
  ['SCHEDULE_EXACT_ALARM', 'Точные будильники на Android 12/12L (API 31–32). Пользователь включает вручную — приложение открывает нужный экран.'],
  ['USE_EXACT_ALARM', 'Точные будильники на Android 13+ выдаются автоматически (для календарей и планировщиков).'],
  ['RECEIVE_BOOT_COMPLETED', 'Восстановление напоминаний после перезагрузки.'],
  ['VIBRATE', 'Вибрация в уведомлениях.'],
];

const flow = [
  'Вы сохраняете задачу → PlannerRepository пишет её в Room и отменяет все старые будильники этой задачи.',
  'TaskRules.planReminders() находит ближайшее будущее срабатывание для каждого выбранного смещения, пропуская выполненные дни.',
  'ReminderScheduler ставит setExactAndAllowWhileIdle (PendingIntent на NotificationReceiver).',
  'Будильник срабатывает → ресивер проверяет, что задача актуальна и не выполнена → показывает уведомление и ставит следующий будильник (так работают повторы).',
  '«Выполнено» отмечает вхождение в Room; «Отложить» ставит одноразовый будильник через 10 минут.',
  'После перезагрузки BootReceiver повторяет шаги 2–3 для всех задач.',
];

export function Overview({ onOpen }: Props) {
  return (
    <div className="space-y-8">
      <section>
        <h3 className="mb-3 text-lg font-semibold text-slate-900">Что где реализовано</h3>
        <div className="grid gap-3 md:grid-cols-2">
          {features.map((f) => (
            <div key={f.title} className="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
              <h4 className="font-semibold text-[#2B5B84]">{f.title}</h4>
              <p className="mt-1 text-sm leading-relaxed text-slate-600">{f.text}</p>
              <div className="mt-3 flex flex-wrap gap-1.5">
                {f.files.map((p) => (
                  <button
                    key={p}
                    onClick={() => onOpen(p)}
                    className="rounded-lg bg-[#EAF2FC] px-2 py-1 font-mono text-[11px] text-[#2B5B84] transition hover:bg-[#DCE9F7]"
                  >
                    {p.split('/').pop()}
                  </button>
                ))}
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm sm:p-7">
        <h3 className="mb-3 text-lg font-semibold text-slate-900">Путь напоминания</h3>
        <ol className="space-y-3">
          {flow.map((s, i) => (
            <li key={i} className="flex gap-3 text-sm leading-relaxed text-slate-600">
              <span className="mt-0.5 flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-[#DCE9F7] text-xs font-bold text-[#2B5B84]">
                {i + 1}
              </span>
              {s}
            </li>
          ))}
        </ol>
      </section>

      <section className="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm sm:p-7">
        <h3 className="mb-3 text-lg font-semibold text-slate-900">Разрешения в манифесте</h3>
        <div className="divide-y divide-slate-100">
          {permissions.map(([name, text]) => (
            <div key={name} className="flex flex-col gap-1 py-3 sm:flex-row sm:gap-6">
              <code className="shrink-0 font-mono text-[12.5px] font-semibold text-[#2B5B84] sm:w-60">{name}</code>
              <p className="text-sm text-slate-600">{text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="rounded-3xl border border-amber-200 bg-amber-50 p-5 sm:p-7">
        <h3 className="mb-2 text-lg font-semibold text-amber-900">Важно знать</h3>
        <ul className="list-disc space-y-2 pl-5 text-sm leading-relaxed text-amber-900/90">
          <li>
            Код написан без запуска Gradle-сборки Android (в среде, где он создавался, нет Android SDK). Откройте
            проект в Android Studio и сделайте Sync: возможны мелкие правки версий библиотек или импортов.
          </li>
          <li>
            Разрешение <code>USE_EXACT_ALARM</code> в Google Play разрешено только будильникам и календарям. Для
            личного использования это не важно; при публикации оставьте только <code>SCHEDULE_EXACT_ALARM</code>.
          </li>
          <li>Удаление повторяющейся задачи удаляет всю серию; выполнение отмечается по каждому дню отдельно.</li>
          <li>Тексты интерфейса на русском написаны прямо в коде (без strings.xml) — так проще читать и править.</li>
        </ul>
      </section>
    </div>
  );
}
