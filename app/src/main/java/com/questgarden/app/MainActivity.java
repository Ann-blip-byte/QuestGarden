package com.questgarden.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.content.res.ColorStateList;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    private QuestGardenApp app;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(Color.parseColor("#FFF7EF"));
        window.setNavigationBarColor(Color.parseColor("#FFF7EF"));
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        app = new QuestGardenApp(this);
        setContentView(app);
    }

    @Override
    protected void onDestroy() {
        if (app != null) app.destroy();
        super.onDestroy();
    }

    static final class QuestGardenApp extends LinearLayout {
        private final Activity activity;
        private final SharedPreferences prefs;
        private final FrameLayout content;
        private final LinearLayout nav;
        private final Handler timerHandler = new Handler(Looper.getMainLooper());
        private final Runnable timerRunnable;

        private final int ink = Color.parseColor("#263229");
        private final int muted = Color.parseColor("#667167");
        private final int cream = Color.parseColor("#FFF7EF");
        private final int card = Color.argb(178, 255, 255, 255);
        private final int stroke = Color.argb(150, 255, 255, 255);
        private final int sage = Color.parseColor("#AFCDB6");
        private final int moss = Color.parseColor("#5F8068");
        private final int clay = Color.parseColor("#DAA28D");
        private final int peach = Color.parseColor("#FFD9C5");
        private final int lavender = Color.parseColor("#D9CCFF");
        private final int sand = Color.parseColor("#F6EAD9");
        private final int danger = Color.parseColor("#B7776E");

        private final Quest[] questPool = new Quest[] {
                new Quest("Тихий старт", "10 минут без телефона. Положи экраном вниз и просто выдохни.", "Фокус", 28, 6),
                new Quest("7 вещей", "Убери ровно 7 случайных вещей вокруг себя. Не больше, не меньше.", "Дом", 24, 5),
                new Quest("Вода + пауза", "Выпей стакан воды и сделай 5 спокойных вдохов.", "Тело", 22, 5),
                new Quest("Мини-прогулка", "Выйди на 8 минут или пройди 700 шагов дома/на улице.", "Тело", 30, 7),
                new Quest("Фокус-рывок", "15 минут делай одно маленькое дело без переключений.", "Фокус", 35, 8),
                new Quest("Добрый пинг", "Отправь человеку короткое приятное сообщение без повода.", "Люди", 26, 6),
                new Quest("Чистый стол", "Очисти место, где работаешь или отдыхаешь. Только поверхность.", "Дом", 27, 6),
                new Quest("План на 3", "Запиши 3 реальные вещи, которые можно сделать сегодня.", "Разум", 25, 5),
                new Quest("2 минуты", "Начни отложенное дело на 2 минуты, не обещая продолжать.", "Разум", 30, 7),
                new Quest("Без шума", "12 минут без музыки, ленты и уведомлений.", "Фокус", 24, 5),
                new Quest("Один ящик", "Разбери один ящик, полку или папку. Только один маленький участок.", "Дом", 32, 7),
                new Quest("Плечи вниз", "Сделай лёгкую растяжку шеи и плеч 3 минуты.", "Тело", 20, 4),
                new Quest("Спасибо", "Напиши одно короткое спасибо человеку или себе в заметках.", "Люди", 23, 5),
                new Quest("Чек мыслей", "Запиши, что сейчас грузит, и рядом один следующий маленький шаг.", "Разум", 28, 6),
                new Quest("Ноль вкладок", "Закрой лишние вкладки/приложения и оставь только нужное.", "Фокус", 26, 5)
        };

        private final String[] themeNames = {"Утро", "Лаванда", "Лес", "Закат"};
        private final int[] themeCosts = {0, 60, 90, 120};
        private final String[] decorNames = {"Скамейка", "Пруд", "Фонарь"};
        private final int[] decorCosts = {45, 75, 105};

        private int xp;
        private int level;
        private int streak;
        private int coins;
        private int completedToday;
        private int totalCompleted;
        private int focusSessions;
        private int focusMinutes;
        private int dailyDoneMask;
        private int dailyDay;
        private int[] dailyQuestIds = new int[] {0, 1, 2};
        private int themeIndex;
        private int purchasedThemes;
        private int purchasedDecors;
        private int wateredDay;
        private int focusCount;
        private int bodyCount;
        private int mindCount;
        private int peopleCount;
        private int homeCount;
        private final List<String> customTasks = new ArrayList<>();
        private int selectedTab = 0;
        private int selectedFocusMinutes = 15;
        private int remainingSeconds = selectedFocusMinutes * 60;
        private boolean timerRunning;
        private long timerEndAt;
        private TextView timerLabel;
        private TextView timerHint;
        private Button timerMainButton;

        QuestGardenApp(Activity activity) {
            super(activity);
            this.activity = activity;
            this.prefs = activity.getSharedPreferences("quest_garden_v2", Context.MODE_PRIVATE);
            setOrientation(VERTICAL);
            setWillNotDraw(false);
            loadState();

            content = new FrameLayout(activity);
            nav = new LinearLayout(activity);
            nav.setOrientation(HORIZONTAL);
            nav.setGravity(Gravity.CENTER);
            nav.setPadding(dp(10), dp(8), dp(10), dp(10));
            addView(content, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
            addView(nav, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(74)));

            timerRunnable = new Runnable() {
                @Override
                public void run() {
                    tickTimer();
                }
            };

            buildNav();
            render();
        }

        void destroy() {
            timerHandler.removeCallbacksAndMessages(null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            Palette pal = palette();
            p.setShader(new LinearGradient(0, 0, getWidth(), getHeight(), pal.bg, pal.bg2, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, getWidth(), getHeight(), p);
            p.setShader(new RadialGradient(getWidth() * 0.1f, dp(130), dp(170), Color.argb(70, 255, 214, 188), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP));
            canvas.drawCircle(getWidth() * 0.1f, dp(130), dp(170), p);
            p.setShader(new RadialGradient(getWidth() * 0.85f, getHeight() * 0.42f, dp(210), Color.argb(60, 188, 210, 190), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP));
            canvas.drawCircle(getWidth() * 0.85f, getHeight() * 0.42f, dp(210), p);
            p.setShader(new RadialGradient(getWidth() * 0.55f, getHeight() * 0.78f, dp(190), Color.argb(55, 210, 198, 255), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP));
            canvas.drawCircle(getWidth() * 0.55f, getHeight() * 0.78f, dp(190), p);
            p.setShader(null);
        }

        private void loadState() {
            xp = prefs.getInt("xp", 0);
            level = Math.max(1, xp / 100 + 1);
            streak = prefs.getInt("streak", 0);
            coins = prefs.getInt("coins", 0);
            completedToday = prefs.getInt("completed_today", 0);
            totalCompleted = prefs.getInt("total_completed", 0);
            focusSessions = prefs.getInt("focus_sessions", 0);
            focusMinutes = prefs.getInt("focus_minutes", 0);
            dailyDoneMask = prefs.getInt("daily_done_mask", 0);
            dailyDay = prefs.getInt("daily_day", 0);
            themeIndex = prefs.getInt("theme_index", 0);
            purchasedThemes = prefs.getInt("purchased_themes", 1);
            purchasedDecors = prefs.getInt("purchased_decors", 0);
            wateredDay = prefs.getInt("watered_day", -1);
            focusCount = prefs.getInt("cat_focus", 0);
            bodyCount = prefs.getInt("cat_body", 0);
            mindCount = prefs.getInt("cat_mind", 0);
            peopleCount = prefs.getInt("cat_people", 0);
            homeCount = prefs.getInt("cat_home", 0);
            selectedFocusMinutes = prefs.getInt("selected_focus", 15);
            remainingSeconds = selectedFocusMinutes * 60;
            loadDailyQuests();
            loadCustomTasks();

            int today = dayKey(0);
            int lastSeen = prefs.getInt("last_seen_day", today);
            int lastCompleted = prefs.getInt("last_completed_day", -1);
            if (lastSeen != today) {
                completedToday = 0;
                dailyDoneMask = 0;
                if (lastCompleted != dayKey(-1)) streak = 0;
                prefs.edit().putInt("last_seen_day", today).apply();
            }
            if (dailyDay != today) {
                generateDailyQuests(today);
                dailyDoneMask = 0;
                completedToday = 0;
            }
            saveState();
        }

        private void loadDailyQuests() {
            String ids = prefs.getString("daily_ids", "0,1,2");
            String[] parts = ids.split(",");
            for (int i = 0; i < 3; i++) {
                int value = i;
                if (i < parts.length) {
                    try { value = Integer.parseInt(parts[i].trim()); } catch (Exception ignored) {}
                }
                dailyQuestIds[i] = Math.max(0, Math.min(questPool.length - 1, value));
            }
        }

        private void loadCustomTasks() {
            customTasks.clear();
            String raw = prefs.getString("custom_tasks", "");
            if (raw == null || raw.trim().isEmpty()) return;
            String[] lines = raw.split("\\n");
            for (String line : lines) {
                String clean = line.trim();
                if (!clean.isEmpty()) customTasks.add(clean);
            }
        }

        private void saveCustomTasks() {
            StringBuilder sb = new StringBuilder();
            for (String task : customTasks) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(task.replace("\n", " ").trim());
            }
            prefs.edit().putString("custom_tasks", sb.toString()).apply();
        }

        private void saveState() {
            level = Math.max(1, xp / 100 + 1);
            prefs.edit()
                    .putInt("xp", xp)
                    .putInt("streak", streak)
                    .putInt("coins", coins)
                    .putInt("completed_today", completedToday)
                    .putInt("total_completed", totalCompleted)
                    .putInt("focus_sessions", focusSessions)
                    .putInt("focus_minutes", focusMinutes)
                    .putInt("daily_done_mask", dailyDoneMask)
                    .putInt("daily_day", dailyDay)
                    .putString("daily_ids", dailyQuestIds[0] + "," + dailyQuestIds[1] + "," + dailyQuestIds[2])
                    .putInt("theme_index", themeIndex)
                    .putInt("purchased_themes", purchasedThemes)
                    .putInt("purchased_decors", purchasedDecors)
                    .putInt("watered_day", wateredDay)
                    .putInt("cat_focus", focusCount)
                    .putInt("cat_body", bodyCount)
                    .putInt("cat_mind", mindCount)
                    .putInt("cat_people", peopleCount)
                    .putInt("cat_home", homeCount)
                    .putInt("selected_focus", selectedFocusMinutes)
                    .putInt("last_seen_day", dayKey(0))
                    .apply();
        }

        private int dayKey(int offsetDays) {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_YEAR, offsetDays);
            return c.get(Calendar.YEAR) * 10000 + (c.get(Calendar.MONTH) + 1) * 100 + c.get(Calendar.DAY_OF_MONTH);
        }

        private String shortDay(int offsetDays) {
            Calendar c = Calendar.getInstance();
            c.add(Calendar.DAY_OF_YEAR, offsetDays);
            String[] names = {"Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб"};
            return names[c.get(Calendar.DAY_OF_WEEK) - 1];
        }

        private void generateDailyQuests(int day) {
            dailyDay = day;
            Random r = new Random(day * 31L + 17L);
            for (int i = 0; i < 3; i++) {
                int candidate;
                boolean duplicate;
                do {
                    candidate = r.nextInt(questPool.length);
                    duplicate = false;
                    for (int j = 0; j < i; j++) if (dailyQuestIds[j] == candidate) duplicate = true;
                } while (duplicate);
                dailyQuestIds[i] = candidate;
            }
            prefs.edit().putInt("daily_day", dailyDay)
                    .putString("daily_ids", dailyQuestIds[0] + "," + dailyQuestIds[1] + "," + dailyQuestIds[2])
                    .apply();
        }

        private void buildNav() {
            nav.removeAllViews();
            String[] labels = {"Сад", "Квесты", "Фокус", "Лавка", "Статы"};
            String[] icons = {"🌱", "✓", "◷", "✦", "▥"};
            for (int i = 0; i < labels.length; i++) {
                final int tab = i;
                TextView b = new TextView(activity);
                b.setText(icons[i] + "\n" + labels[i]);
                b.setTextSize(11);
                b.setGravity(Gravity.CENTER);
                b.setTypeface(Typeface.create(Typeface.DEFAULT, tab == selectedTab ? Typeface.BOLD : Typeface.NORMAL));
                b.setTextColor(tab == selectedTab ? ink : muted);
                b.setBackground(round(tab == selectedTab ? Color.argb(150, 255, 255, 255) : Color.argb(70, 255, 255, 255), dp(22), stroke));
                b.setOnClickListener(v -> {
                    selectedTab = tab;
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    buildNav();
                    render();
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
                lp.setMargins(dp(3), 0, dp(3), 0);
                nav.addView(b, lp);
            }
        }

        private void render() {
            content.removeAllViews();
            if (selectedTab == 0) renderGarden();
            else if (selectedTab == 1) renderQuests();
            else if (selectedTab == 2) renderFocus();
            else if (selectedTab == 3) renderShop();
            else renderStats();
            invalidate();
        }

        private ScrollView baseScroll() {
            ScrollView scroll = new ScrollView(activity);
            scroll.setFillViewport(false);
            scroll.setClipToPadding(false);
            scroll.setPadding(0, 0, 0, dp(10));
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(VERTICAL);
            box.setPadding(dp(20), dp(24), dp(20), dp(18));
            scroll.addView(box, new ScrollView.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            content.addView(scroll, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
            return scroll;
        }

        private LinearLayout scrollContent(ScrollView scroll) {
            return (LinearLayout) scroll.getChildAt(0);
        }

        private void renderGarden() {
            ScrollView scroll = baseScroll();
            LinearLayout box = scrollContent(scroll);
            header(box, "QuestGarden", "сад маленьких побед", "LVL " + level);
            statGrid(box);

            LinearLayout gardenCard = cardBox();
            TextView title = text("Твой сад прогресса", 20, ink, true);
            gardenCard.addView(title);
            gardenCard.addView(text(progressPhrase(), 13, muted, false));
            GardenCanvasView garden = new GardenCanvasView(activity, this);
            LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(268));
            glp.setMargins(0, dp(12), 0, 0);
            gardenCard.addView(garden, glp);
            LinearLayout.LayoutParams lp = matchWrap();
            lp.setMargins(0, dp(14), 0, 0);
            box.addView(gardenCard, lp);

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(HORIZONTAL);
            actions.setGravity(Gravity.CENTER);
            Button water = primaryButton(wateredDay == dayKey(0) ? "Полито сегодня" : "Полить сад +5 XP");
            water.setEnabled(wateredDay != dayKey(0));
            water.setOnClickListener(v -> waterGarden());
            Button random = softButton("Случайный мини-квест");
            random.setOnClickListener(v -> {
                selectedTab = 1;
                buildNav();
                render();
            });
            actions.addView(water, new LinearLayout.LayoutParams(0, dp(48), 1.15f));
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(0, dp(48), 1f);
            rlp.setMargins(dp(10), 0, 0, 0);
            actions.addView(random, rlp);
            gardenCard.addView(actions, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

            box.addView(sectionTitle("Сегодня"), topMargin(dp(18)));
            for (int i = 0; i < 3; i++) box.addView(questRow(i, false), topMargin(dp(10)));
        }

        private void renderQuests() {
            ScrollView scroll = baseScroll();
            LinearLayout box = scrollContent(scroll);
            header(box, "Квесты", "3 ежедневных + свои задачи", completedToday + "/3");
            xpBar(box);

            box.addView(sectionTitle("Квесты дня"), topMargin(dp(16)));
            for (int i = 0; i < 3; i++) box.addView(questRow(i, true), topMargin(dp(10)));

            LinearLayout custom = cardBox();
            custom.addView(text("Свой квест", 20, ink, true));
            custom.addView(text("Добавь маленькое дело, которое реально закрыть за 5–20 минут.", 13, muted, false));
            EditText input = new EditText(activity);
            input.setHint("Например: разобрать рюкзак");
            input.setSingleLine(false);
            input.setMaxLines(2);
            input.setTextColor(ink);
            input.setHintTextColor(Color.argb(150, 102, 113, 103));
            input.setTextSize(14);
            input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(90) });
            input.setPadding(dp(14), 0, dp(14), 0);
            input.setBackground(round(Color.argb(115, 255, 255, 255), dp(18), Color.argb(150, 255, 255, 255)));
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, dp(54));
            ilp.setMargins(0, dp(12), 0, 0);
            custom.addView(input, ilp);
            Button add = primaryButton("Добавить");
            add.setOnClickListener(v -> {
                String clean = input.getText().toString().trim();
                if (clean.length() < 3) {
                    toast("Слишком коротко. Добавь конкретный мини-шаг.");
                    return;
                }
                customTasks.add(clean.replace("\n", " "));
                saveCustomTasks();
                hideKeyboard(input);
                toast("Квест добавлен");
                render();
            });
            custom.addView(add, topMarginFixed(dp(12), dp(48)));
            box.addView(custom, topMargin(dp(18)));

            box.addView(sectionTitle("Мои квесты"), topMargin(dp(18)));
            if (customTasks.isEmpty()) {
                box.addView(emptyCard("Пока нет своих квестов. Добавь что-то маленькое: 5–20 минут, один понятный шаг."), topMargin(dp(10)));
            } else {
                for (int i = 0; i < customTasks.size(); i++) box.addView(customTaskRow(i), topMargin(dp(10)));
            }
        }

        private void renderFocus() {
            ScrollView scroll = baseScroll();
            LinearLayout box = scrollContent(scroll);
            header(box, "Фокус", "таймер без лишней суеты", focusSessions + " сесс.");

            LinearLayout timer = cardBox();
            timer.setGravity(Gravity.CENTER_HORIZONTAL);
            timer.addView(text("Фокус-сессия", 20, ink, true));
            timer.addView(text("Запусти таймер. Когда закончится — сад получит XP и новую отметку.", 13, muted, false));

            timerLabel = text(formatTime(remainingSeconds), 54, ink, true);
            timerLabel.setGravity(Gravity.CENTER);
            timer.addView(timerLabel, topMargin(dp(18)));
            timerHint = text(timerRunning ? "Идёт сессия. Не переключайся." : "Выбери длительность и нажми старт.", 13, muted, false);
            timerHint.setGravity(Gravity.CENTER);
            timer.addView(timerHint);

            LinearLayout durations = new LinearLayout(activity);
            durations.setOrientation(HORIZONTAL);
            int[] mins = {5, 15, 25};
            for (int m : mins) {
                Button b = selectedFocusMinutes == m ? primaryButton(m + " мин") : softButton(m + " мин");
                b.setOnClickListener(v -> {
                    if (timerRunning) {
                        toast("Сначала поставь таймер на паузу");
                        return;
                    }
                    selectedFocusMinutes = m;
                    remainingSeconds = m * 60;
                    saveState();
                    render();
                });
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(44), 1f);
                blp.setMargins(dp(4), dp(18), dp(4), 0);
                durations.addView(b, blp);
            }
            timer.addView(durations, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

            LinearLayout controls = new LinearLayout(activity);
            controls.setOrientation(HORIZONTAL);
            timerMainButton = primaryButton(timerRunning ? "Пауза" : "Старт");
            timerMainButton.setOnClickListener(v -> toggleTimer());
            Button reset = softButton("Сброс");
            reset.setOnClickListener(v -> resetTimer());
            controls.addView(timerMainButton, new LinearLayout.LayoutParams(0, dp(50), 1.25f));
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(0, dp(50), 1f);
            resetLp.setMargins(dp(10), 0, 0, 0);
            controls.addView(reset, resetLp);
            timer.addView(controls, topMargin(dp(14)));
            box.addView(timer, topMargin(dp(14)));

            LinearLayout stats = cardBox();
            stats.addView(text("Фокус-статистика", 20, ink, true));
            stats.addView(metricLine("Сессий", String.valueOf(focusSessions)));
            stats.addView(metricLine("Минут в фокусе", focusMinutes + " мин"));
            stats.addView(metricLine("Награда за завершение", "+" + focusRewardXp() + " XP / +" + focusRewardCoins() + " монет"));
            box.addView(stats, topMargin(dp(18)));
        }

        private void renderShop() {
            ScrollView scroll = baseScroll();
            LinearLayout box = scrollContent(scroll);
            header(box, "Лавка сада", "темы и декор за монеты", coins + " монет");

            box.addView(sectionTitle("Темы"), topMargin(dp(16)));
            for (int i = 0; i < themeNames.length; i++) box.addView(themeRow(i), topMargin(dp(10)));

            box.addView(sectionTitle("Декор"), topMargin(dp(18)));
            for (int i = 0; i < decorNames.length; i++) box.addView(decorRow(i), topMargin(dp(10)));
        }

        private void renderStats() {
            ScrollView scroll = baseScroll();
            LinearLayout box = scrollContent(scroll);
            header(box, "Статы", "что реально растёт", totalCompleted + " побед");
            statGrid(box);
            xpBar(box);

            LinearLayout week = cardBox();
            week.addView(text("Неделя", 20, ink, true));
            week.addView(text("Сколько квестов закрывалось в последние 7 дней.", 13, muted, false));
            WeekView weekView = new WeekView(activity, this);
            week.addView(weekView, topMarginFixed(dp(12), dp(118)));
            box.addView(week, topMargin(dp(18)));

            LinearLayout cats = cardBox();
            cats.addView(text("Баланс категорий", 20, ink, true));
            int max = Math.max(1, Math.max(focusCount, Math.max(bodyCount, Math.max(mindCount, Math.max(peopleCount, homeCount)))));
            cats.addView(categoryBar("Фокус", focusCount, max, moss));
            cats.addView(categoryBar("Тело", bodyCount, max, Color.parseColor("#B8846F")));
            cats.addView(categoryBar("Разум", mindCount, max, Color.parseColor("#8175A8")));
            cats.addView(categoryBar("Люди", peopleCount, max, Color.parseColor("#C48693")));
            cats.addView(categoryBar("Дом", homeCount, max, Color.parseColor("#9A8A62")));
            box.addView(cats, topMargin(dp(18)));

            LinearLayout achievements = cardBox();
            achievements.addView(text("Ачивки", 20, ink, true));
            achievements.addView(achievement("Первый росток", totalCompleted >= 1));
            achievements.addView(achievement("Серия 3 дня", streak >= 3));
            achievements.addView(achievement("10 маленьких побед", totalCompleted >= 10));
            achievements.addView(achievement("Фокус-мастер", focusSessions >= 5));
            achievements.addView(achievement("Коллекционер сада", Integer.bitCount(purchasedDecors) >= 2));
            box.addView(achievements, topMargin(dp(18)));
        }

        private void header(LinearLayout box, String title, String subtitle, String pill) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout titles = new LinearLayout(activity);
            titles.setOrientation(VERTICAL);
            TextView t = text(title, 31, ink, true);
            TextView sub = text(subtitle, 14, muted, false);
            titles.addView(t);
            titles.addView(sub);
            row.addView(titles, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            TextView pillView = text(pill, 12, moss, true);
            pillView.setGravity(Gravity.CENTER);
            pillView.setBackground(round(Color.argb(145, 255, 255, 255), dp(24), stroke));
            row.addView(pillView, new LinearLayout.LayoutParams(dp(104), dp(42)));
            box.addView(row, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        }

        private void statGrid(LinearLayout box) {
            LinearLayout row1 = new LinearLayout(activity);
            row1.setOrientation(HORIZONTAL);
            row1.addView(statCard("XP", String.valueOf(xp)), new LinearLayout.LayoutParams(0, dp(78), 1f));
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, dp(78), 1f);
            sp.setMargins(dp(10), 0, 0, 0);
            row1.addView(statCard("Монеты", String.valueOf(coins)), sp);
            box.addView(row1, topMargin(dp(18)));

            LinearLayout row2 = new LinearLayout(activity);
            row2.setOrientation(HORIZONTAL);
            row2.addView(statCard("Серия", streak + " дн."), new LinearLayout.LayoutParams(0, dp(78), 1f));
            LinearLayout.LayoutParams sp2 = new LinearLayout.LayoutParams(0, dp(78), 1f);
            sp2.setMargins(dp(10), 0, 0, 0);
            row2.addView(statCard("Сегодня", completedToday + "/3"), sp2);
            box.addView(row2, topMargin(dp(10)));
        }

        private LinearLayout statCard(String label, String value) {
            LinearLayout c = new LinearLayout(activity);
            c.setOrientation(VERTICAL);
            c.setPadding(dp(16), dp(12), dp(16), dp(10));
            c.setBackground(round(Color.argb(130, 255, 255, 255), dp(22), stroke));
            c.addView(text(label, 12, muted, false));
            TextView val = text(value, 20, ink, true);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(6), 0, 0);
            c.addView(val, lp);
            return c;
        }

        private void xpBar(LinearLayout box) {
            LinearLayout c = cardBox();
            c.addView(text("Уровень " + level, 20, ink, true));
            int progress = xp % 100;
            ProgressBar bar = new ProgressBar(activity, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(100);
            bar.setProgress(progress);
            if (android.os.Build.VERSION.SDK_INT >= 21) {
                bar.setProgressTintList(ColorStateList.valueOf(moss));
                bar.setProgressBackgroundTintList(ColorStateList.valueOf(Color.argb(70, 95, 124, 102)));
            }
            c.addView(bar, topMarginFixed(dp(10), dp(10)));
            c.addView(text((100 - progress) + " XP до следующего уровня", 12, muted, false), topMargin(dp(8)));
            box.addView(c, topMargin(dp(18)));
        }

        private LinearLayout questRow(int index, boolean detailed) {
            Quest q = questPool[dailyQuestIds[index]];
            boolean done = (dailyDoneMask & (1 << index)) != 0;
            LinearLayout c = cardBox();
            c.setPadding(dp(16), dp(15), dp(16), dp(15));
            LinearLayout top = new LinearLayout(activity);
            top.setOrientation(HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(VERTICAL);
            TextView name = text(q.title, 18, ink, true);
            texts.addView(name);
            TextView meta = text(q.category + " · +" + q.xp + " XP · +" + q.coins + " монет", 12, muted, false);
            texts.addView(meta, topMargin(dp(2)));
            top.addView(texts, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            TextView chip = text(done ? "готово" : "активно", 11, done ? moss : Color.parseColor("#8C6F3E"), true);
            chip.setGravity(Gravity.CENTER);
            chip.setBackground(round(done ? Color.argb(90, 175, 205, 182) : Color.argb(110, 255, 233, 188), dp(18), Color.TRANSPARENT));
            top.addView(chip, new LinearLayout.LayoutParams(dp(74), dp(32)));
            c.addView(top);
            c.addView(text(q.description, 14, muted, false), topMargin(dp(10)));
            if (detailed) {
                LinearLayout buttons = new LinearLayout(activity);
                buttons.setOrientation(HORIZONTAL);
                Button complete = done ? softButton("Уже сделано") : primaryButton("Сделано");
                complete.setEnabled(!done);
                complete.setOnClickListener(v -> completeDailyQuest(index));
                Button swap = softButton("Заменить");
                swap.setEnabled(!done);
                swap.setOnClickListener(v -> swapQuest(index));
                buttons.addView(complete, new LinearLayout.LayoutParams(0, dp(46), 1f));
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, dp(46), 0.85f);
                slp.setMargins(dp(10), 0, 0, 0);
                buttons.addView(swap, slp);
                c.addView(buttons, topMargin(dp(14)));
            } else if (!done) {
                Button complete = primaryButton("Закрыть +" + q.xp + " XP");
                complete.setOnClickListener(v -> completeDailyQuest(index));
                c.addView(complete, topMarginFixed(dp(12), dp(46)));
            }
            return c;
        }

        private LinearLayout customTaskRow(int index) {
            LinearLayout c = cardBox();
            c.setPadding(dp(16), dp(15), dp(16), dp(15));
            TextView label = text(customTasks.get(index), 16, ink, true);
            c.addView(label);
            c.addView(text("Свой квест · +20 XP · +4 монеты", 12, muted, false), topMargin(dp(4)));
            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(HORIZONTAL);
            Button done = primaryButton("Сделано");
            done.setOnClickListener(v -> completeCustomTask(index));
            Button del = dangerButton("Удалить");
            del.setOnClickListener(v -> {
                customTasks.remove(index);
                saveCustomTasks();
                toast("Удалено");
                render();
            });
            actions.addView(done, new LinearLayout.LayoutParams(0, dp(46), 1f));
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(0, dp(46), 0.8f);
            dlp.setMargins(dp(10), 0, 0, 0);
            actions.addView(del, dlp);
            c.addView(actions, topMargin(dp(14)));
            return c;
        }

        private LinearLayout themeRow(int index) {
            boolean bought = (purchasedThemes & (1 << index)) != 0;
            boolean active = themeIndex == index;
            LinearLayout c = cardBox();
            c.setPadding(dp(16), dp(15), dp(16), dp(15));
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(VERTICAL);
            texts.addView(text(themeNames[index], 18, ink, true));
            texts.addView(text(bought ? (active ? "Выбрана" : "Куплена") : themeCosts[index] + " монет", 12, muted, false), topMargin(dp(3)));
            row.addView(texts, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            Button b = active ? softButton("Активна") : bought ? primaryButton("Выбрать") : primaryButton("Купить");
            b.setEnabled(!active);
            b.setOnClickListener(v -> buyOrSelectTheme(index));
            row.addView(b, new LinearLayout.LayoutParams(dp(108), dp(46)));
            c.addView(row);
            return c;
        }

        private LinearLayout decorRow(int index) {
            boolean bought = (purchasedDecors & (1 << index)) != 0;
            LinearLayout c = cardBox();
            c.setPadding(dp(16), dp(15), dp(16), dp(15));
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(VERTICAL);
            texts.addView(text(decorNames[index], 18, ink, true));
            texts.addView(text(bought ? "Стоит в саду" : decorCosts[index] + " монет", 12, muted, false), topMargin(dp(3)));
            row.addView(texts, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            Button b = bought ? softButton("Куплено") : primaryButton("Купить");
            b.setEnabled(!bought);
            b.setOnClickListener(v -> buyDecor(index));
            row.addView(b, new LinearLayout.LayoutParams(dp(108), dp(46)));
            c.addView(row);
            return c;
        }

        private LinearLayout categoryBar(String label, int value, int max, int color) {
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(VERTICAL);
            box.setPadding(0, dp(12), 0, 0);
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(text(label, 14, ink, true), new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
            row.addView(text(String.valueOf(value), 13, muted, false));
            box.addView(row);
            FrameLayout bar = new FrameLayout(activity);
            bar.setBackground(round(Color.argb(65, 95, 124, 102), dp(7), Color.TRANSPARENT));
            View fill = new View(activity);
            fill.setBackground(round(color, dp(7), Color.TRANSPARENT));
            FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(0, dp(10));
            float ratio = Math.max(0.05f, value / (float) max);
            bar.post(() -> {
                FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) fill.getLayoutParams();
                p.width = Math.max(dp(8), (int) (bar.getWidth() * ratio));
                fill.setLayoutParams(p);
            });
            bar.addView(fill, flp);
            box.addView(bar, topMarginFixed(dp(7), dp(10)));
            return box;
        }

        private TextView achievement(String label, boolean unlocked) {
            TextView v = text((unlocked ? "✓ " : "○ ") + label, 15, unlocked ? ink : muted, unlocked);
            v.setPadding(dp(14), dp(10), dp(14), dp(10));
            v.setBackground(round(unlocked ? Color.argb(105, 175, 205, 182) : Color.argb(80, 255, 255, 255), dp(18), stroke));
            return v;
        }

        private TextView metricLine(String left, String right) {
            TextView v = text(left + ": " + right, 15, ink, false);
            v.setPadding(0, dp(10), 0, 0);
            return v;
        }

        private TextView sectionTitle(String title) {
            return text(title, 20, ink, true);
        }

        private LinearLayout emptyCard(String message) {
            LinearLayout c = cardBox();
            c.addView(text(message, 14, muted, false));
            return c;
        }

        private String progressPhrase() {
            if (totalCompleted == 0) return "Сделай первый квест — и тут начнёт расти жизнь.";
            if (completedToday >= 3) return "Сегодня сад закрыт на 100%. Красиво идёшь.";
            if (streak >= 7) return "Неделя серии — это уже привычка, а не случайность.";
            if (Integer.bitCount(purchasedDecors) >= 2) return "Сад уже с характером: декор начинает собираться.";
            if (level >= 5) return "Уровень " + level + ": растения стали плотнее и выше.";
            return "Каждый маленький квест добавляет росток, монеты и форму саду.";
        }

        private void completeDailyQuest(int index) {
            if ((dailyDoneMask & (1 << index)) != 0) return;
            Quest q = questPool[dailyQuestIds[index]];
            dailyDoneMask |= (1 << index);
            award(q.xp, q.coins, q.category, true);
            toast("+" + q.xp + " XP · +" + q.coins + " монет");
            render();
        }

        private void completeCustomTask(int index) {
            if (index < 0 || index >= customTasks.size()) return;
            customTasks.remove(index);
            saveCustomTasks();
            award(20, 4, "Разум", false);
            toast("Свой квест закрыт: +20 XP");
            render();
        }

        private void swapQuest(int index) {
            if ((dailyDoneMask & (1 << index)) != 0) return;
            Random r = new Random(System.currentTimeMillis());
            int candidate;
            boolean duplicate;
            do {
                candidate = r.nextInt(questPool.length);
                duplicate = false;
                for (int i = 0; i < 3; i++) if (i != index && dailyQuestIds[i] == candidate) duplicate = true;
            } while (duplicate || candidate == dailyQuestIds[index]);
            dailyQuestIds[index] = candidate;
            saveState();
            toast("Квест заменён");
            render();
        }

        private void award(int addXp, int addCoins, String category, boolean dailySlot) {
            int today = dayKey(0);
            boolean firstVictoryToday = prefs.getInt("last_completed_day", -1) != today;
            xp += addXp;
            coins += addCoins;
            if (dailySlot) completedToday = Math.min(3, completedToday + 1);
            totalCompleted++;
            if (firstVictoryToday) streak++;
            prefs.edit()
                    .putInt("last_completed_day", today)
                    .putInt("day_count_" + today, prefs.getInt("day_count_" + today, 0) + 1)
                    .apply();
            addCategory(category);
            saveState();
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        }

        private void addCategory(String category) {
            if (category == null) return;
            if (category.equals("Фокус")) focusCount++;
            else if (category.equals("Тело")) bodyCount++;
            else if (category.equals("Разум")) mindCount++;
            else if (category.equals("Люди")) peopleCount++;
            else if (category.equals("Дом")) homeCount++;
            else mindCount++;
        }

        private void waterGarden() {
            int today = dayKey(0);
            if (wateredDay == today) return;
            wateredDay = today;
            xp += 5;
            coins += 1;
            saveState();
            toast("Сад полит: +5 XP, +1 монета");
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            render();
        }

        private void buyOrSelectTheme(int index) {
            boolean bought = (purchasedThemes & (1 << index)) != 0;
            if (!bought) {
                if (coins < themeCosts[index]) {
                    toast("Не хватает монет");
                    return;
                }
                coins -= themeCosts[index];
                purchasedThemes |= (1 << index);
            }
            themeIndex = index;
            saveState();
            toast(themeNames[index] + " выбрана");
            render();
        }

        private void buyDecor(int index) {
            boolean bought = (purchasedDecors & (1 << index)) != 0;
            if (bought) return;
            if (coins < decorCosts[index]) {
                toast("Не хватает монет");
                return;
            }
            coins -= decorCosts[index];
            purchasedDecors |= (1 << index);
            saveState();
            toast(decorNames[index] + " теперь в саду");
            render();
        }

        private void toggleTimer() {
            if (timerRunning) {
                remainingSeconds = Math.max(1, (int) ((timerEndAt - SystemClock.elapsedRealtime()) / 1000));
                timerRunning = false;
                timerHandler.removeCallbacks(timerRunnable);
            } else {
                if (remainingSeconds <= 0) remainingSeconds = selectedFocusMinutes * 60;
                timerRunning = true;
                timerEndAt = SystemClock.elapsedRealtime() + remainingSeconds * 1000L;
                timerHandler.post(timerRunnable);
            }
            updateTimerUi();
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }

        private void resetTimer() {
            timerRunning = false;
            timerHandler.removeCallbacks(timerRunnable);
            remainingSeconds = selectedFocusMinutes * 60;
            updateTimerUi();
        }

        private void tickTimer() {
            if (!timerRunning) return;
            remainingSeconds = Math.max(0, (int) ((timerEndAt - SystemClock.elapsedRealtime() + 999) / 1000));
            updateTimerUi();
            if (remainingSeconds <= 0) {
                timerRunning = false;
                timerHandler.removeCallbacks(timerRunnable);
                focusSessions++;
                focusMinutes += selectedFocusMinutes;
                award(focusRewardXp(), focusRewardCoins(), "Фокус", false);
                remainingSeconds = selectedFocusMinutes * 60;
                toast("Фокус завершён: +" + focusRewardXp() + " XP");
                render();
                return;
            }
            timerHandler.postDelayed(timerRunnable, 250);
        }

        private int focusRewardXp() {
            return selectedFocusMinutes == 5 ? 12 : selectedFocusMinutes == 15 ? 32 : 55;
        }

        private int focusRewardCoins() {
            return selectedFocusMinutes == 5 ? 3 : selectedFocusMinutes == 15 ? 8 : 14;
        }

        private void updateTimerUi() {
            if (timerLabel != null) timerLabel.setText(formatTime(remainingSeconds));
            if (timerHint != null) timerHint.setText(timerRunning ? "Идёт сессия. Не переключайся." : "Пауза. Можно продолжить или сбросить.");
            if (timerMainButton != null) timerMainButton.setText(timerRunning ? "Пауза" : "Старт");
        }

        private String formatTime(int sec) {
            int m = sec / 60;
            int s = sec % 60;
            return String.format(Locale.getDefault(), "%02d:%02d", m, s);
        }

        private int weekCount(int offset) {
            return prefs.getInt("day_count_" + dayKey(offset), 0);
        }

        private LinearLayout cardBox() {
            LinearLayout c = new LinearLayout(activity);
            c.setOrientation(VERTICAL);
            c.setPadding(dp(18), dp(18), dp(18), dp(18));
            c.setBackground(round(card, dp(30), stroke));
            if (android.os.Build.VERSION.SDK_INT >= 21) c.setElevation(dp(1));
            return c;
        }

        private TextView text(String value, int sp, int color, boolean bold) {
            TextView tv = new TextView(activity);
            tv.setText(value);
            tv.setTextSize(sp);
            tv.setTextColor(color);
            tv.setIncludeFontPadding(true);
            tv.setLineSpacing(dp(1), 1.0f);
            tv.setTypeface(Typeface.create(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL));
            return tv;
        }

        private Button primaryButton(String value) {
            Button b = new Button(activity);
            b.setText(value);
            b.setAllCaps(false);
            b.setTextSize(13);
            b.setTextColor(Color.WHITE);
            b.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            b.setPadding(dp(8), 0, dp(8), 0);
            b.setBackground(round(moss, dp(18), Color.TRANSPARENT));
            return b;
        }

        private Button softButton(String value) {
            Button b = new Button(activity);
            b.setText(value);
            b.setAllCaps(false);
            b.setTextSize(13);
            b.setTextColor(ink);
            b.setPadding(dp(8), 0, dp(8), 0);
            b.setBackground(round(Color.argb(135, 255, 255, 255), dp(18), stroke));
            return b;
        }

        private Button dangerButton(String value) {
            Button b = softButton(value);
            b.setTextColor(danger);
            return b;
        }

        private GradientDrawable round(int fill, float radius, int strokeColor) {
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.RECTANGLE);
            g.setColor(fill);
            g.setCornerRadius(radius);
            if (strokeColor != Color.TRANSPARENT) g.setStroke(dp(1), strokeColor);
            return g;
        }

        private LinearLayout.LayoutParams matchWrap() {
            return new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        }

        private LinearLayout.LayoutParams topMargin(float top) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, (int) top, 0, 0);
            return lp;
        }

        private LinearLayout.LayoutParams topMarginFixed(float top, float height) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, (int) height);
            lp.setMargins(0, (int) top, 0, 0);
            return lp;
        }

        private void toast(String msg) {
            Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show();
        }

        private void hideKeyboard(View v) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        }

        private int dp(float value) {
            return Math.round(value * getResources().getDisplayMetrics().density);
        }

        private Palette palette() {
            if (themeIndex == 1) return new Palette(Color.parseColor("#F7F0FF"), Color.parseColor("#EADFFF"), Color.parseColor("#CABDFF"), Color.parseColor("#8A7AB7"));
            if (themeIndex == 2) return new Palette(Color.parseColor("#F3F7EA"), Color.parseColor("#DCEAD8"), Color.parseColor("#AFCDB6"), Color.parseColor("#55755D"));
            if (themeIndex == 3) return new Palette(Color.parseColor("#FFF1E8"), Color.parseColor("#FFD1B8"), Color.parseColor("#EAA489"), Color.parseColor("#9A665A"));
            return new Palette(Color.parseColor("#FFF7EF"), Color.parseColor("#F5EEE7"), Color.parseColor("#BFD7C4"), Color.parseColor("#5F8068"));
        }
    }

    static final class Quest {
        final String title;
        final String description;
        final String category;
        final int xp;
        final int coins;
        Quest(String title, String description, String category, int xp, int coins) {
            this.title = title;
            this.description = description;
            this.category = category;
            this.xp = xp;
            this.coins = coins;
        }
    }

    static final class Palette {
        final int bg;
        final int bg2;
        final int plant;
        final int dark;
        Palette(int bg, int bg2, int plant, int dark) {
            this.bg = bg;
            this.bg2 = bg2;
            this.plant = plant;
            this.dark = dark;
        }
    }

    static final class GardenCanvasView extends View {
        private final QuestGardenApp app;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private float pulse;

        GardenCanvasView(Context context, QuestGardenApp app) {
            super(context);
            this.app = app;
            setWillNotDraw(false);
            ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
            animator.setDuration(2200);
            animator.setRepeatMode(ValueAnimator.REVERSE);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(a -> {
                pulse = (float) a.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            Palette pal = app.palette();

            r.set(0, 0, w, h);
            p.setShader(new LinearGradient(0, 0, w, h, Color.argb(110, 255, 255, 255), Color.argb(70, 255, 255, 255), Shader.TileMode.CLAMP));
            canvas.drawRoundRect(r, app.dp(26), app.dp(26), p);
            p.setShader(null);

            p.setShader(new RadialGradient(w * 0.75f, h * 0.18f, app.dp(110), Color.argb(85, 255, 255, 255), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP));
            canvas.drawCircle(w * 0.75f, h * 0.18f, app.dp(110), p);
            p.setShader(null);

            float groundY = h * 0.78f;
            Path ground = new Path();
            ground.moveTo(app.dp(16), groundY);
            ground.cubicTo(w * 0.25f, groundY - app.dp(38), w * 0.72f, groundY - app.dp(38), w - app.dp(16), groundY);
            ground.lineTo(w - app.dp(16), h - app.dp(20));
            ground.lineTo(app.dp(16), h - app.dp(20));
            ground.close();
            p.setShader(new LinearGradient(0, groundY - app.dp(40), w, h, pal.plant, Color.argb(130, 255, 255, 255), Shader.TileMode.CLAMP));
            canvas.drawPath(ground, p);
            p.setShader(null);

            drawDecor(canvas, w, h, groundY, pal);
            int plants = Math.max(3, Math.min(18, app.totalCompleted + app.level + 2));
            for (int i = 0; i < plants; i++) drawPlant(canvas, i, plants, w, groundY, pal);
            drawButterflies(canvas, w, h, pal);
        }

        private void drawPlant(Canvas canvas, int index, int total, float w, float groundY, Palette pal) {
            float span = w - app.dp(58);
            float ratio = total == 1 ? 0.5f : index / (float) (total - 1);
            float x = app.dp(29) + span * ratio;
            float noise = (float) Math.sin(index * 12.989f + app.totalCompleted) * app.dp(8);
            float h = app.dp(36 + ((index * 17 + app.xp) % 84));
            h *= 0.86f + 0.14f * pulse;
            x += noise;

            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(app.dp(3));
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(pal.dark);
            Path stem = new Path();
            stem.moveTo(x, groundY);
            stem.cubicTo(x - app.dp(7), groundY - h * 0.35f, x + app.dp(8), groundY - h * 0.65f, x, groundY - h);
            canvas.drawPath(stem, p);
            p.setStyle(Paint.Style.FILL);

            p.setColor(index % 2 == 0 ? pal.plant : Color.argb(220, 118, 150, 118));
            drawLeaf(canvas, x - app.dp(2), groundY - h * 0.43f, app.dp(14), -1);
            if (h > app.dp(48)) drawLeaf(canvas, x + app.dp(4), groundY - h * 0.62f, app.dp(13), 1);

            if ((index + app.totalCompleted) % 3 == 0) drawFlower(canvas, x, groundY - h, app.dp(8 + index % 4));
            else {
                p.setColor(Color.argb(230, 102, 139, 107));
                canvas.drawCircle(x, groundY - h, app.dp(5), p);
            }
        }

        private void drawLeaf(Canvas canvas, float x, float y, float size, int side) {
            Path leaf = new Path();
            leaf.moveTo(x, y);
            leaf.cubicTo(x + side * size, y - size, x + side * size * 1.5f, y + size * 0.5f, x, y + size * 0.65f);
            leaf.cubicTo(x - side * size * 0.15f, y + size * 0.25f, x - side * size * 0.15f, y - size * 0.25f, x, y);
            canvas.drawPath(leaf, p);
        }

        private void drawFlower(Canvas canvas, float x, float y, float rad) {
            int[] colors = {Color.parseColor("#EDA19A"), Color.parseColor("#D3C1FF"), Color.parseColor("#F4C28F")};
            p.setColor(colors[(int) ((x + y) % colors.length + colors.length) % colors.length]);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2 * i / 6 + pulse * 0.12;
                canvas.drawCircle(x + (float) Math.cos(a) * rad, y + (float) Math.sin(a) * rad, rad * 0.55f, p);
            }
            p.setColor(Color.parseColor("#FFF0AE"));
            canvas.drawCircle(x, y, rad * 0.55f, p);
        }

        private void drawDecor(Canvas canvas, float w, float h, float groundY, Palette pal) {
            if ((app.purchasedDecors & 2) != 0) {
                r.set(w * 0.56f, groundY + app.dp(10), w * 0.84f, groundY + app.dp(43));
                p.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom, Color.parseColor("#BFDDE4"), Color.parseColor("#8FBCBF"), Shader.TileMode.CLAMP));
                canvas.drawOval(r, p);
                p.setShader(null);
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(app.dp(2));
                p.setColor(Color.argb(120, 255, 255, 255));
                canvas.drawOval(r, p);
                p.setStyle(Paint.Style.FILL);
            }
            if ((app.purchasedDecors & 1) != 0) {
                p.setColor(Color.parseColor("#9B735F"));
                r.set(app.dp(34), groundY - app.dp(6), app.dp(118), groundY + app.dp(4));
                canvas.drawRoundRect(r, app.dp(5), app.dp(5), p);
                p.setStrokeWidth(app.dp(4));
                canvas.drawLine(app.dp(48), groundY + app.dp(4), app.dp(42), groundY + app.dp(35), p);
                canvas.drawLine(app.dp(104), groundY + app.dp(4), app.dp(110), groundY + app.dp(35), p);
            }
            if ((app.purchasedDecors & 4) != 0) {
                float x = w - app.dp(54);
                p.setColor(Color.parseColor("#6E695E"));
                p.setStrokeWidth(app.dp(3));
                canvas.drawLine(x, groundY - app.dp(66), x, groundY + app.dp(16), p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.argb(160, 255, 228, 151));
                canvas.drawCircle(x, groundY - app.dp(66), app.dp(14 + pulse * 3), p);
                p.setColor(Color.parseColor("#8B7A5D"));
                r.set(x - app.dp(12), groundY - app.dp(78), x + app.dp(12), groundY - app.dp(55));
                canvas.drawRoundRect(r, app.dp(8), app.dp(8), p);
            }
        }

        private void drawButterflies(Canvas canvas, float w, float h, Palette pal) {
            int count = Math.min(5, 1 + app.streak / 2 + app.level / 4);
            p.setStyle(Paint.Style.FILL);
            for (int i = 0; i < count; i++) {
                float x = w * (0.18f + 0.16f * i) + (float) Math.sin(pulse * 5 + i) * app.dp(12);
                float y = h * (0.18f + 0.07f * (i % 3)) + (float) Math.cos(pulse * 4 + i) * app.dp(8);
                p.setColor(Color.argb(115, 154, 124, 190));
                canvas.drawCircle(x - app.dp(3), y, app.dp(3), p);
                canvas.drawCircle(x + app.dp(3), y, app.dp(3), p);
                p.setColor(Color.argb(130, 96, 128, 104));
                canvas.drawCircle(x, y + app.dp(1), app.dp(1.5f), p);
            }
        }
    }

    static final class WeekView extends View {
        private final QuestGardenApp app;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();

        WeekView(Context context, QuestGardenApp app) {
            super(context);
            this.app = app;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            float gap = app.dp(8);
            float cellW = (w - gap * 6) / 7f;
            int max = 1;
            int[] counts = new int[7];
            for (int i = 0; i < 7; i++) {
                counts[i] = app.weekCount(i - 6);
                if (counts[i] > max) max = counts[i];
            }
            for (int i = 0; i < 7; i++) {
                float left = i * (cellW + gap);
                float ratio = counts[i] / (float) max;
                p.setColor(Color.argb(75, 255, 255, 255));
                r.set(left, app.dp(24), left + cellW, h - app.dp(22));
                canvas.drawRoundRect(r, app.dp(14), app.dp(14), p);
                int fillAlpha = counts[i] == 0 ? 40 : 105 + Math.min(100, counts[i] * 25);
                p.setColor(Color.argb(fillAlpha, 95, 128, 104));
                float fillTop = r.bottom - Math.max(app.dp(8), r.height() * Math.max(0.08f, ratio));
                RectF fill = new RectF(r.left, fillTop, r.right, r.bottom);
                canvas.drawRoundRect(fill, app.dp(14), app.dp(14), p);

                p.setColor(app.muted);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTextSize(app.dp(10));
                p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                canvas.drawText(app.shortDay(i - 6), left + cellW / 2f, app.dp(13), p);
                p.setTextSize(app.dp(12));
                canvas.drawText(String.valueOf(counts[i]), left + cellW / 2f, h - app.dp(5), p);
                p.setTextAlign(Paint.Align.LEFT);
            }
        }
    }
}
