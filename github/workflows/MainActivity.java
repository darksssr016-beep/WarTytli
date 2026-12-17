package com.darksssr016.wartytli;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends Activity {

    static class Tank {
        String name, rarity;
        int color, power;
        String emoji;

        Tank(String name, String rarity, int color, int power, String emoji) {
            this.name = name;
            this.rarity = rarity;
            this.color = color;
            this.power = power;
            this.emoji = emoji;
        }
    }

    Random rnd = new Random();
    Handler handler = new Handler(Looper.getMainLooper());

    Tank playerTank = null;
    Tank enemyTank = null;
    int playerHp = 100, enemyHp = 100;
    boolean playerTurn = true, gameOver = false;
    List<String> battleLog = new ArrayList<>();

    LinearLayout root;
    TextView tvEnemyHp, tvPlayerHp, tvLog, tvResult;
    ProgressBar pbEnemy, pbPlayer;
    Button btnRoll, btnMenu;
    ScrollView logScroll;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#12151C"));
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        setContentView(root);
        showCaseScreen();
    }

    int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    GradientDrawable bg(int color, int radiusDp, int strokeColor) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        if (strokeColor != 0) g.setStroke(dp(2), strokeColor);
        return g;
    }

    Tank rollTank() {
        int roll = rnd.nextInt(100);
        String[] names;
        String rarity;
        int color, minP, maxP;
        String[] emojis;

        if (roll < 50) {
            rarity = "Обычный"; color = 0xFF9E9E9E;
            names = new String[]{"Т-26", "БТ-7", "Т-70"};
            emojis = new String[]{"🛡️", "🚙", "⛺"};
            minP = 10; maxP = 30;
        } else if (roll < 80) {
            rarity = "Редкий"; color = 0xFF42A5F5;
            names = new String[]{"Т-34", "КВ-1", "Шерман"};
            emojis = new String[]{"🚀", "🏰", "🎯"};
            minP = 30; maxP = 50;
        } else if (roll < 95) {
            rarity = "Эпический"; color = 0xFFAB47BC;
            names = new String[]{"ИС-2", "Тигр", "Пантера"};
            emojis = new String[]{"⚡", "🐯", "🐆"};
            minP = 50; maxP = 70;
        } else {
            rarity = "Легендарный"; color = 0xFFFFA726;
            names = new String[]{"Маус", "ИС-7", "Объект 279"};
            emojis = new String[]{"👑", "🔥", "💎"};
            minP = 70; maxP = 90;
        }
        int idx = rnd.nextInt(names.length);
        int power = minP + rnd.nextInt(maxP - minP + 1);
        return new Tank(names[idx], rarity, color, power, emojis[idx]);
    }

    Tank rollEnemy() {
        return new Tank("Враг", "Обычный", 0xFFEF5350, 20 + rnd.nextInt(41), "💀");
    }

    void showCaseScreen() {
        root.removeAllViews();

        TextView title = new TextView(this);
        title.setText("🎁 WarTytli: Кейс с танками");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(20), dp(20), dp(20), dp(20));
        card.setBackground(bg(0xFF1E2430, 16, 0xFF2E3846));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        cardLp.setMargins(0, dp(16), 0, dp(16));
        root.addView(card, cardLp);

        if (playerTank == null) {
            TextView hint = new TextView(this);
            hint.setText("Открой кейс — выбей свой первый танк!\nШанс зависит от редкости.");
            hint.setTextColor(0xFFB0BEC5);
            hint.setTextSize(16);
            hint.setGravity(Gravity.CENTER);
            card.addView(hint);
        } else {
            TextView emoji = new TextView(this);
            emoji.setText(playerTank.emoji);
            emoji.setTextSize(64);
            emoji.setGravity(Gravity.CENTER);
            card.addView(emoji);

            TextView name = new TextView(this);
            name.setText(playerTank.name);
            name.setTextColor(Color.WHITE);
            name.setTextSize(24);
            name.setTypeface(null, Typeface.BOLD);
            name.setGravity(Gravity.CENTER);
            card.addView(name);

            TextView rar = new TextView(this);
            rar.setText(playerTank.rarity);
            rar.setTextColor(playerTank.color);
            rar.setTextSize(16);
            rar.setTypeface(null, Typeface.BOLD);
            rar.setGravity(Gravity.CENTER);
            card.addView(rar);

            TextView pow = new TextView(this);
            pow.setText("Мощность: " + playerTank.power);
            pow.setTextColor(Color.WHITE);
            pow.setTextSize(18);
            pow.setGravity(Gravity.CENTER);
            pow.setPadding(0, dp(8), 0, 0);
            card.addView(pow);
        }

        Button btnCase = new Button(this);
        btnCase.setText(playerTank == null ? "Открыть кейс 🎁" : "Ещё кейс 🎁");
        btnCase.setTextSize(18);
        btnCase.setTextColor(Color.WHITE);
        btnCase.setAllCaps(false);
        btnCase.setBackground(bg(0xFFE65100, 14, 0));
        btnCase.setOnClickListener(v -> {
            playerTank = rollTank();
            showCaseScreen();
        });
        root.addView(btnCase);

        if (playerTank != null) {
            Button btnBattle = new Button(this);
            btnBattle.setText("В бой ⚔️");
            btnBattle.setTextSize(18);
            btnBattle.setTextColor(Color.WHITE);
            btnBattle.setAllCaps(false);
            btnBattle.setBackground(bg(0xFF2E7D32, 14, 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(10), 0, 0);
            root.addView(btnBattle, lp);
            btnBattle.setOnClickListener(v -> startBattle());
        }
    }

    void startBattle() {
        enemyTank = rollEnemy();
        playerHp = 100;
        enemyHp = 100;
        playerTurn = true;
        gameOver = false;
        battleLog.clear();
        battleLog.add("⚔️ Бой начался! Твой ход.");
        showBattleScreen();
    }

    void showBattleScreen() {
        root.removeAllViews();

        TextView title = new TextView(this);
        title.setText("⚔️ БОЙ");
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        LinearLayout tanksRow = new LinearLayout(this);
        tanksRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rowLp.setMargins(0, dp(10), 0, dp(10));
        root.addView(tanksRow, rowLp);

        LinearLayout left = buildTankPanel("ТЫ", playerTank, true);
        LinearLayout right = buildTankPanel("ВРАГ", enemyTank, false);
        tanksRow.addView(left, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tanksRow.addView(right, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        logScroll = new ScrollView(this);
        logScroll.setBackground(bg(0xFF1E2430, 12, 0xFF2E3846));
        logScroll.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        root.addView(logScroll, scrollLp);

        tvLog = new TextView(this);
        tvLog.setTextColor(0xFFE0E0E0);
        tvLog.setTextSize(14);
        logScroll.addView(tvLog);

        tvResult = new TextView(this);
        tvResult.setTextSize(24);
        tvResult.setTypeface(null, Typeface.BOLD);
        tvResult.setGravity(Gravity.CENTER);
        tvResult.setPadding(0, dp(8), 0, dp(8));
        root.addView(tvResult);

        btnRoll = new Button(this);
        btnRoll.setText("Бросить кубик 🎲");
        btnRoll.setTextSize(18);
        btnRoll.setTextColor(Color.WHITE);
        btnRoll.setAllCaps(false);
        btnRoll.setBackground(bg(0xFF1565C0, 14, 0));
        btnRoll.setOnClickListener(v -> playerRoll());
        root.addView(btnRoll);

        btnMenu = new Button(this);
        btnMenu.setText("В меню");
        btnMenu.setTextSize(16);
        btnMenu.setTextColor(Color.WHITE);
        btnMenu.setAllCaps(false);
        btnMenu.setBackground(bg(0xFF455A64, 14, 0));
        btnMenu.setVisibility(View.GONE);
        LinearLayout.LayoutParams menuLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        menuLp.setMargins(0, dp(8), 0, 0);
        root.addView(btnMenu, menuLp);
        btnMenu.setOnClickListener(v -> showCaseScreen());

        updateBattleUI();
    }

    LinearLayout buildTankPanel(String label, Tank t, boolean isPlayer) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER);
        panel.setBackground(bg(0xFF1E2430, 12, t.color));
        panel.setPadding(dp(8), dp(10), dp(8), dp(10));

        TextView tvTitle = new TextView(this);
        tvTitle.setText(label);
        tvTitle.setTextColor(0xFFB0BEC5);
        tvTitle.setTextSize(12);
        tvTitle.setTypeface(null, Typeface.BOLD);
        panel.addView(tvTitle);

        TextView tvEmoji = new TextView(this);
        tvEmoji.setText(t.emoji);
        tvEmoji.setTextSize(40);
        panel.addView(tvEmoji);

        TextView tvName = new TextView(this);
        tvName.setText(t.name);
        tvName.setTextColor(Color.WHITE);
        tvName.setTextSize(14);
        tvName.setTypeface(null, Typeface.BOLD);
        panel.addView(tvName);

        TextView tvPow = new TextView(this);
        tvPow.setText("Мощь: " + t.power);
        tvPow.setTextColor(t.color);
        tvPow.setTextSize(12);
        panel.addView(tvPow);

        TextView tvHp = new TextView(this);
        tvHp.setText("HP: 100/100");
        tvHp.setTextColor(Color.WHITE);
        tvHp.setTextSize(13);
        panel.addView(tvHp);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        pb.setProgress(100);
        LinearLayout.LayoutParams pbLp = new LinearLayout.LayoutParams(dp(100), dp(8));
        pbLp.setMargins(0, dp(4), 0, 0);
        panel.addView(pb, pbLp);

        if (isPlayer) {
            tvPlayerHp = tvHp;
            pbPlayer = pb;
        } else {
            tvEnemyHp = tvHp;
            pbEnemy = pb;
        }
        return panel;
    }

    void playerRoll() {
        if (!playerTurn || gameOver) return;
        int dice = 1 + rnd.nextInt(20);
        int dmg;
        String msg;
        if (dice == 20) {
            dmg = enemyHp;
            msg = "🎲💥 Ты выбил 20 — КРИТ! Мгновенное уничтожение!";
        } else if (dice == 1) {
            dmg = 0;
            msg = "🎲 Ты выбил 1 — промах!";
        } else {
            dmg = dice + playerTank.power;
            msg = "🎲 Ты выбил " + dice + " → урон " + dmg;
        }
        enemyHp = Math.max(0, enemyHp - dmg);
        battleLog.add(msg);

        if (enemyHp == 0) {
            finishBattle("ТЫ");
        } else {
            playerTurn = false;
            updateBattleUI();
            handler.postDelayed(this::enemyRoll, 900);
        }
    }

    void enemyRoll() {
        if (gameOver) return;
        int dice = 1 + rnd.nextInt(20);
        int dmg;
        String msg;
        if (dice == 20) {
            dmg = playerHp;
            msg = "💀💥 Враг выбил 20 — КРИТ! Ты уничтожен!";
        } else if (dice == 1) {
            dmg = 0;
            msg = "💀 Враг выбил 1 — промах!";
        } else {
            dmg = dice + enemyTank.power;
            msg = "💀 Враг выбил " + dice + " → урон " + dmg;
        }
        playerHp = Math.max(0, playerHp - dmg);
        battleLog.add(msg);

        if (playerHp == 0) {
            finishBattle("ВРАГ");
        } else {
            playerTurn = true;
            updateBattleUI();
        }
    }

    void finishBattle(String winner) {
        gameOver = true;
        if ("ТЫ".equals(winner)) {
            tvResult.setText("🏆 ПОБЕДА!");
            tvResult.setTextColor(0xFF66BB6A);
        } else {
            tvResult.setText("💀 ПОРАЖЕНИЕ");
            tvResult.setTextColor(0xFFEF5350);
        }
        updateBattleUI();
    }

    void updateBattleUI() {
        tvPlayerHp.setText("HP: " + playerHp + "/100");
        tvEnemyHp.setText("HP: " + enemyHp + "/100");
        pbPlayer.setProgress(playerHp);
        pbEnemy.setProgress(enemyHp);

        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, battleLog.size() - 12);
        for (int i = start; i < battleLog.size(); i++) {
            sb.append(battleLog.get(i)).append("\n");
        }
        tvLog.setText(sb.toString());

        if (gameOver) {
            btnRoll.setVisibility(View.GONE);
            btnMenu.setVisibility(View.VISIBLE);
        } else if (playerTurn) {
            btnRoll.setText("Бросить кубик 🎲");
            btnRoll.setEnabled(true);
        } else {
            btnRoll.setText("Ход врага...");
            btnRoll.setEnabled(false);
        }

        logScroll.post(() -> logScroll.fullScroll(View.FOCUS_DOWN));
    }
}
