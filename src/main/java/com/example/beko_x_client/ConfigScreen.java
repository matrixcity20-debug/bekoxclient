package com.example.beko_x_client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * Beko X Client — config ekranı (v3 — blur + layout düzeltmesi).
 *
 * DÜZELTMELER
 * ───────────
 * 1. shouldBlurBackground() → false
 *    MC 1.21, Screen açıkken oyun dünyasına otomatik Gauss bulanıklığı
 *    uygular. Bu override o efekti tamamen kapatır.
 *
 * 2. Arkaplan gradient alfa değeri 0xFF (tam opak).
 *    Yarı-şeffaf fill olsa bile arkadan sızan bulanık dünya görünürdü.
 *
 * 3. Dinamik CARD_H / CARD_SPACING.
 *    Sabit 42 px kart yüksekliği küçük GUI ölçeklerinde (scale=2, ~300 px
 *    ekran yüksekliği) nav butonlarına çakışıyordu.
 *    Artık kullanılabilir alana göre hesaplanır; minimum 26 px'e kadar
 *    küçülür, yine de sığmazsa ITEMS_PER_PAGE azaltılır.
 *
 * 4. Nav butonları her zaman ekranın altında sabit — kartların üstüne
 *    asla binmez.
 */
public class ConfigScreen extends Screen {

    // ── Banner sabitleri ──────────────────────────────────────────────────────
    private final Screen parent;
    private static final String     MOD_ID        = "beko_x_client";
    private static final Identifier TITLE_TEXTURE =
            Identifier.of(MOD_ID, "textures/gui/title.png");
    private static final int   TEX_W            = 680;
    private static final int   TEX_H            = 121;
    private static final float IMG_MAX_W_RATIO  = 0.80f;
    private static final float IMG_MAX_H_RATIO  = 0.22f;
    private static final int   IMG_TOP_MARGIN   = 8;

    // ── Layout sabitleri ──────────────────────────────────────────────────────
    private static final int IDEAL_ITEMS_PER_PAGE = 4;
    private static final int IDEAL_CARD_H         = 36;  // küçüldü: 42 → 36
    private static final int IDEAL_CARD_SPACING   = 6;   // küçüldü: 9  → 6
    private static final int MIN_CARD_H           = 26;
    private static final int CARD_MARGIN_X        = 50;
    private static final int ACCENT_W             = 5;
    private static final int NAV_H                = 30;  // nav alanı rezervi (buton + boşluk)
    private static final int NAV_BTN_W            = 76;
    private static final int NAV_BTN_H            = 20;
    private static final int CLOSE_BTN_W          = 96;

    // ── Hesaplanan layout değerleri (init'te doldurulur) ─────────────────────
    private int   imgX, imgY;
    private float imgScale;
    private int   cardsStartY;  // banner altı
    private int   cardH;        // o an geçerli kart yüksekliği
    private int   cardSpacing;  // o an geçerli kart aralığı
    private int   itemsPerPage; // o an geçerli sayfa başı öğe sayısı

    // ── Sayfa durumu ─────────────────────────────────────────────────────────
    private int currentPage = 0;

    private static final int LINE_WIDTH_SENTINEL = -1;
    private final List<Object> allItems   = new ArrayList<>();
    private final List<int[]>  cardBounds = new ArrayList<>(); // {x,y,w,h,itemIdx}

    // ── Yapıcı ───────────────────────────────────────────────────────────────
    public ConfigScreen(Screen parent) {
        super(Text.literal("BEKO X CLIENT"));
        this.parent = parent;
    }

    // ── MC 1.21.4 blur API — iki katmanlı koruma ─────────────────────────────
    // Katman 1: getBlurRadius() → 0  (Screen API, varsa kullanılır)
    // Katman 2: GameRendererMixin    (GameRenderer.renderBlur() direkt iptal)
    // @Override yok — bu metodun Screen'de olup olmadığına bakılmaksızın derler.
    public float getBlurRadius() {
        return 0.0f;
    }

    // ── Banner layout hesabı ──────────────────────────────────────────────────
    private void recalcImageLayout() {
        float maxW = width  * IMG_MAX_W_RATIO;
        float maxH = height * IMG_MAX_H_RATIO;
        imgScale   = Math.min(maxW / TEX_W, maxH / TEX_H);
        imgX       = (width - (int)(TEX_W * imgScale)) / 2;
        imgY       = IMG_TOP_MARGIN;
        cardsStartY = imgY + (int)(TEX_H * imgScale) + 12;
    }

    /**
     * Nav rezervi + kart alanı için uygun card_h, card_spacing ve
     * items_per_page değerlerini hesaplar.
     * Önce ideal değerleri dener; sığmazsa kart yüksekliğini küçültür;
     * hâlâ sığmazsa sayfa başı öğe sayısını azaltır.
     */
    private void recalcCardLayout() {
        int available = height - cardsStartY - NAV_H - 8; // 8 px ek güvenlik boşluğu

        for (int n = IDEAL_ITEMS_PER_PAGE; n >= 1; n--) {
            // İdeal değerlerden başla, sonra küçült
            for (int ch = IDEAL_CARD_H; ch >= MIN_CARD_H; ch -= 2) {
                int cs = Math.max(3, IDEAL_CARD_SPACING - (IDEAL_CARD_H - ch) / 2);
                int required = n * ch + (n - 1) * cs;
                if (required <= available) {
                    itemsPerPage = n;
                    cardH        = ch;
                    cardSpacing  = cs;
                    return;
                }
            }
        }
        // Son çare: 1 öğe, minimum yükseklik
        itemsPerPage = 1;
        cardH        = MIN_CARD_H;
        cardSpacing  = 3;
    }

    private int totalPages() {
        return Math.max(1, (allItems.size() + itemsPerPage - 1) / itemsPerPage);
    }

    /** Kartları nav butonlarına çakışmadan dikey ortalar. */
    private int calcFirstCardY(int itemCount) {
        int navY      = height - NAV_H;
        int available = navY - cardsStartY - 4;
        int totalH    = itemCount * cardH + Math.max(0, itemCount - 1) * cardSpacing;
        int offset    = Math.max(4, (available - totalH) / 2);
        return cardsStartY + offset;
    }

    // ── init ─────────────────────────────────────────────────────────────────
    @Override
    protected void init() {
        recalcImageLayout();

        allItems.clear();
        ModuleManager mm = BekoXClient.getInstance().getModuleManager();
        for (Module mod : mm.getModules()) allItems.add(mod);
        allItems.add(LINE_WIDTH_SENTINEL);

        // Sayfa sınırlarını koru
        recalcCardLayout();
        if (currentPage >= totalPages()) currentPage = totalPages() - 1;

        buildPageWidgets();
    }

    private void buildPageWidgets() {
        int cardW     = width - 2 * CARD_MARGIN_X;
        int cardX     = CARD_MARGIN_X;
        int pageStart = currentPage * itemsPerPage;
        int pageEnd   = Math.min(pageStart + itemsPerPage, allItems.size());
        int itemCount = pageEnd - pageStart;
        int firstCardY = calcFirstCardY(itemCount);

        // Çizgi kalınlığı kartı için − / + butonları
        for (int i = pageStart; i < pageEnd; i++) {
            if (!(allItems.get(i) instanceof Integer)) continue;
            int localIdx = i - pageStart;
            int cardY    = firstCardY + localIdx * (cardH + cardSpacing);
            int btnSz    = 22;
            int btnY     = cardY + (cardH - btnSz) / 2;
            int plusX    = cardX + cardW - btnSz - 10;
            int minusX   = plusX - btnSz - 4;

            addDrawableChild(ButtonWidget.builder(Text.literal("−"), b -> {
                ClientConfig cfg = BekoXClient.getInstance().getConfig();
                cfg.espLineWidth = Math.max(1.0f,
                    (float) Math.round((cfg.espLineWidth - 0.5f) * 10) / 10.0f);
                cfg.save();
            }).dimensions(minusX, btnY, btnSz, btnSz).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> {
                ClientConfig cfg = BekoXClient.getInstance().getConfig();
                cfg.espLineWidth = Math.min(5.0f,
                    (float) Math.round((cfg.espLineWidth + 0.5f) * 10) / 10.0f);
                cfg.save();
            }).dimensions(plusX, btnY, btnSz, btnSz).build());
        }

        // Nav butonları — ekranın altında sabit
        int navY    = height - NAV_H + (NAV_H - NAV_BTN_H) / 2;
        int centerX = width / 2;
        int sideGap = CLOSE_BTN_W / 2 + 10;

        ButtonWidget btnPrev = ButtonWidget.builder(Text.literal("◀ Geri"), b -> {
            if (currentPage > 0) { currentPage--; this.init(client, width, height); }
        }).dimensions(centerX - sideGap - NAV_BTN_W, navY, NAV_BTN_W, NAV_BTN_H).build();
        btnPrev.active = currentPage > 0;
        addDrawableChild(btnPrev);

        addDrawableChild(ButtonWidget.builder(Text.literal("Kapat"), b -> close())
            .dimensions(centerX - CLOSE_BTN_W / 2, navY, CLOSE_BTN_W, NAV_BTN_H).build());

        ButtonWidget btnNext = ButtonWidget.builder(Text.literal("İleri ▶"), b -> {
            if (currentPage < totalPages() - 1) { currentPage++; this.init(client, width, height); }
        }).dimensions(centerX + sideGap, navY, NAV_BTN_W, NAV_BTN_H).build();
        btnNext.active = currentPage < totalPages() - 1;
        addDrawableChild(btnNext);
    }

    // ── Fare tıklaması ────────────────────────────────────────────────────────
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (int[] b : cardBounds) {
            if (mouseX >= b[0] && mouseX < b[0] + b[2]
                    && mouseY >= b[1] && mouseY < b[1] + b[3]) {
                Object item = allItems.get(b[4]);
                if (item instanceof Module mod) {
                    mod.toggle();
                    if (client != null && client.player != null) {
                        client.player.sendMessage(Text.literal(
                            "§b[BekoX] §r" + mod.getName()
                            + (mod.isEnabled() ? " §aetkin" : " §cdevre dışı")), true);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // ── Render ───────────────────────────────────────────────────────────────
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {

        // 1. TAM OPAK arkaplan — arkadan bulanık dünya görünmez
        ctx.fill(0, 0, width, height, 0xFF0B0B1C);
        // İnce derinlik gradyanı (sadece görsel; opak)
        ctx.fillGradient(0, 0, width, height / 2, 0x18FFFFFF, 0x00000000);

        // 2. Banner PNG
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        float scaledW = TEX_W * imgScale;
        float scaledH = TEX_H * imgScale;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(imgX + scaledW / 2f, imgY + scaledH / 2f, 0f);
        ctx.getMatrices().scale(imgScale, imgScale, 1f);
        ctx.getMatrices().translate(-TEX_W / 2f, -TEX_H / 2f, 0f);
        ctx.drawTexture(RenderLayer::getGuiTextured,
            TITLE_TEXTURE, 0, 0, 0f, 0f, TEX_W, TEX_H, TEX_W, TEX_H);
        ctx.getMatrices().pop();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        // 3. Banner altı ayraç çizgisi
        int lineY = imgY + (int)(TEX_H * imgScale) + 6;
        ctx.fill(CARD_MARGIN_X, lineY, width - CARD_MARGIN_X, lineY + 1, 0xFF2A2A60);

        // 4. Kartlar
        cardBounds.clear();
        int cardW      = width - 2 * CARD_MARGIN_X;
        int cardX      = CARD_MARGIN_X;
        int pageStart  = currentPage * itemsPerPage;
        int pageEnd    = Math.min(pageStart + itemsPerPage, allItems.size());
        int itemCount  = pageEnd - pageStart;
        int firstCardY = calcFirstCardY(itemCount);

        for (int i = pageStart; i < pageEnd; i++) {
            int localIdx = i - pageStart;
            int cardY    = firstCardY + localIdx * (cardH + cardSpacing);
            Object item  = allItems.get(i);
            boolean hovered = item instanceof Module
                && mouseX >= cardX && mouseX < cardX + cardW
                && mouseY >= cardY && mouseY < cardY + cardH;
            drawCard(ctx, cardX, cardY, cardW, cardH, item, hovered);
            cardBounds.add(new int[]{cardX, cardY, cardW, cardH, i});
        }

        // 5. Sayfa göstergesi (birden fazla sayfa varsa)
        if (totalPages() > 1) {
            String pg = (currentPage + 1) + " / " + totalPages();
            int pw = textRenderer.getWidth(pg);
            ctx.drawText(textRenderer, pg,
                (width - pw) / 2, height - NAV_H - 10, 0x88CCCCFF, false);
        }

        // 6. Widget'lar (butonlar)
        super.render(ctx, mouseX, mouseY, delta);
    }

    // ── Kart çizimi ───────────────────────────────────────────────────────────
    private void drawCard(DrawContext ctx, int x, int y, int w, int h,
                          Object item, boolean hovered) {
        // Arkaplan
        ctx.fill(x, y, x + w, y + h, hovered ? 0xFF1E1E50 : 0xFF131330);

        // Dış çerçeve
        int border = hovered ? 0xFF5555CC : 0xFF252565;
        ctx.fill(x,         y,         x + w,     y + 1,     border);
        ctx.fill(x,         y + h - 1, x + w,     y + h,     border);
        ctx.fill(x,         y,         x + 1,     y + h,     border);
        ctx.fill(x + w - 1, y,         x + w,     y + h,     border);

        // Üst iç parlaklık şeridi
        ctx.fill(x + 1, y + 1, x + w - 1, y + 2, 0x22FFFFFF);

        int textY = y + (h - 8) / 2;

        if (item instanceof Module mod) {
            boolean on = mod.isEnabled();

            // Sol renkli şerit
            int accent = on ? 0xFF00DD77 : 0xFFDD3344;
            ctx.fill(x + 1, y + 1, x + 1 + ACCENT_W, y + h - 1, accent);

            // Modül adı
            ctx.drawText(textRenderer, mod.getName(),
                         x + ACCENT_W + 10, textY, 0xFFEEEEEE, true);

            // Durum rozeti
            String status   = on ? "AÇIK" : "KAPALI";
            int    badgeTxt = on ? 0xFF88FFCC : 0xFFFFAAAA;
            int    badgeBg  = on ? 0xFF005522 : 0xFF551111;
            int    badgeBrd = on ? 0xFF009944 : 0xFF882222;
            int    sw       = textRenderer.getWidth(status);
            int    bPad     = 5;
            int    bw       = sw + bPad * 2;
            int    bh       = Math.min(14, h - 6);
            int    bx       = x + w - bw - 12;
            int    by       = y + (h - bh) / 2;
            ctx.fill(bx, by, bx + bw, by + bh, badgeBg);
            ctx.fill(bx,          by,          bx + bw,      by + 1,      badgeBrd);
            ctx.fill(bx,          by + bh - 1, bx + bw,      by + bh,     badgeBrd);
            ctx.fill(bx,          by,          bx + 1,       by + bh,     badgeBrd);
            ctx.fill(bx + bw - 1, by,          bx + bw,      by + bh,     badgeBrd);
            ctx.drawText(textRenderer, status,
                         bx + bPad, by + (bh - 8) / 2, badgeTxt, false);

        } else {
            // Çizgi kalınlığı kartı
            ctx.fill(x + 1, y + 1, x + 1 + ACCENT_W, y + h - 1, 0xFF3388FF);

            ctx.drawText(textRenderer, "ESP Çizgi Kalınlığı",
                         x + ACCENT_W + 10, textY, 0xFFCCDDFF, true);

            ClientConfig cfg = BekoXClient.getInstance().getConfig();
            String val  = String.format("%.1f px", cfg.espLineWidth);
            int    valW = textRenderer.getWidth(val);
            ctx.drawText(textRenderer, val,
                         x + w - valW - 68, textY, 0xFFFFDD77, false);
        }
    }

    // ── Yardımcılar ──────────────────────────────────────────────────────────
    @Override public void close()           { client.setScreen(parent); }
    @Override public boolean shouldPause()  { return false; }
}
