package com.nadhirfarhansuseno.kajitsuokirumono;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.GameBackend;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.model.PurchaseResult;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.CsvGameHistoryRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.PropertiesProfileRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.core.engine.GameSession;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.Bomb;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.NormalFruit;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.CoinManager;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.InventoryManager;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.MouseInput;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens.ScreenManager;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.window.GamePanel;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameResult;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.PlayerStats;

import java.awt.Color;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class GameRegressionTests {

    private static int passed;
    private static int failed;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");

        run("blade: koordinat tetap virtual saat jendela di-resize", GameRegressionTests::bladeCoordinatesWhenResized);
        run("blade: tebasan melewati buah memotongnya", GameRegressionTests::bladeSlicesFruit);
        run("blade: segmen terakhir saat tombol dilepas ikut terhitung", GameRegressionTests::bladeFinalSegmentCounts);
        run("blade: tebasan tersambung antar-frame", GameRegressionTests::bladeContinuesAcrossFrames);
        run("blade: tebasan baru tidak menyambung dari tebasan lama", GameRegressionTests::bladeNewStrokeDoesNotBridge);
        run("blade: cooldown antar-hit tetap berlaku (aturan game)", GameRegressionTests::bladeCooldownRulePreserved);
        run("blade: bom hitam memotong buah lain (aturan game)", GameRegressionTests::blackBombRulePreserved);
        run("input: buffer lama dibuang saat pindah layar", GameRegressionTests::mouseBuffersClear);
        run("tough fruit: hit pertama menghasilkan event armored, belum terbelah", GameRegressionTests::toughFruitHitEvent);
        run("bom merah: meledak lalu game over", GameRegressionTests::redBombExplodesThenGameOver);
        run("audio: aman dipakai tanpa perangkat audio", GameRegressionTests::audioIsSafe);

        run("backend: profil baru berisi nilai awal", GameRegressionTests::backendDefaults);
        run("backend: rekor, riwayat, dan reload", GameRegressionTests::backendScoresPersist);
        run("backend: toko + penyimpanan upgrade/koin", GameRegressionTests::backendShopPersists);
        run("backend: potion tersimpan & penuh ditolak", GameRegressionTests::backendPotionsPersist);
        run("backend: batas level & koin kurang", GameRegressionTests::backendShopRejections);
        run("backend: stat turun (degradasi) tersimpan persis", GameRegressionTests::backendDegradedStatsPersist);
        run("backend: file save rusak / format lama", GameRegressionTests::backendCorruptAndLegacy);
        run("backend: riwayat dibatasi & baris rusak dilewati", GameRegressionTests::backendHistoryCap);
        run("backend: volume suara tersimpan & dipotong 0..100", GameRegressionTests::backendSettingsPersist);

        System.out.println("\n" + passed + " lulus, " + failed + " gagal");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void bladeCoordinatesWhenResized() throws Exception {
        Path dir = tempDir();
        System.setProperty(GameBackend.DATA_DIR_PROPERTY, dir.toString());

        ScreenManager sm = new ScreenManager();
        GamePanel panel = new GamePanel(sm);
        panel.setSize(1920, 1080);

        int sx = 1440, sy = 810;

        panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, 0, 0, sx, sy, 1, false, MouseEvent.BUTTON1));

        for (int i = 1; i <= 5; i++) {
            panel.dispatchEvent(new MouseEvent(panel, MouseEvent.MOUSE_DRAGGED, 0,
                    MouseEvent.BUTTON1_DOWN_MASK, sx + i * 30, sy, 0, false, 0));
        }

        List<Point> points = panel.getMouseInput().consumeMovementPoints();

        check(points.size() == 6, "jumlah titik harus 6 (bukan dobel), dapat " + points.size());

        for (int i = 0; i < points.size(); i++) {
            check(points.get(i).y == 540, "y harus 540, dapat " + points.get(i).y);
            check(points.get(i).x == 960 + i * 20, "x titik " + i + " salah: " + points.get(i).x);
        }
    }

    private static GameSession newSession() {
        System.setProperty(GameBackend.DATA_DIR_PROPERTY, tempDirUnchecked().toString());
        return new GameSession(new PlayerStats(), new CoinManager(), new InventoryManager());
    }

    private static NormalFruit fruitAt(double x, double y, int durability) {
        return new NormalFruit(x, y, 0, 0, 40, "Apple", Color.RED, durability);
    }

    private static List<Point> pts(int... xy) {
        List<Point> list = new ArrayList<>();
        for (int i = 0; i < xy.length; i += 2) list.add(new Point(xy[i], xy[i + 1]));
        return list;
    }

    private static void bladeSlicesFruit() {
        GameSession session = newSession();
        NormalFruit fruit = fruitAt(500, 300, 1);
        session.addFruit(fruit);

        session.processSlicingPoints(pts(100, 300, 300, 300, 700, 300), true, true);

        check(fruit.isSliced(), "buah harus terbelah");
        check(session.getScoreManager().getScore() > 0, "skor harus bertambah");
    }

    private static void bladeFinalSegmentCounts() {
        GameSession session = newSession();
        NormalFruit fruit = fruitAt(500, 300, 1);
        session.addFruit(fruit);

        session.processSlicingPoints(pts(100, 300, 480, 300, 520, 300), true, false);

        check(fruit.isSliced(), "segmen terakhir sebelum tombol dilepas harus ikut diproses");
    }

    private static void bladeContinuesAcrossFrames() {
        GameSession session = newSession();
        NormalFruit fruit = fruitAt(500, 300, 1);
        session.addFruit(fruit);

        session.processSlicingPoints(pts(100, 300, 400, 300), true, true);
        check(!fruit.isSliced(), "belum boleh terbelah di frame 1");

        session.processSlicingPoints(pts(600, 300), false, true);
        check(fruit.isSliced(), "segmen 400 -> 600 lintas frame harus memotong buah");
    }

    private static void bladeNewStrokeDoesNotBridge() {
        GameSession session = newSession();
        NormalFruit fruit = fruitAt(500, 350, 1);
        session.addFruit(fruit);

        session.processSlicingPoints(pts(100, 100, 120, 100), true, false);
        session.processSlicingPoints(pts(900, 600, 920, 600), true, false);

        check(!fruit.isSliced(), "tidak boleh ada garis tebasan yang menyambungkan dua tebasan");
    }

    private static void bladeCooldownRulePreserved() {
        GameSession session = newSession();
        NormalFruit first = fruitAt(300, 300, 1);
        NormalFruit second = fruitAt(500, 300, 1);
        session.addFruit(first);
        session.addFruit(second);

        session.processSlicingPoints(pts(100, 300, 700, 300), true, true);

        check(first.isSliced() != second.isSliced(), "hanya satu buah yang boleh terbelah dalam satu cooldown");
    }

    private static void blackBombRulePreserved() {
        GameSession session = newSession();
        Bomb bomb = new Bomb(300, 300, 0, 0, 35, false);
        NormalFruit other = fruitAt(900, 500, 3);
        session.addFruit(bomb);
        session.addFruit(other);

        session.processSlicingPoints(pts(200, 300, 400, 300), true, true);

        check(bomb.isSliced(), "bom harus meledak");
        check(other.isSliced(), "ledakan bom hitam harus membelah buah lain");
        check(session.getLives() == GameSession.START_LIVES - 1, "bom hitam mengurangi 1 nyawa");
    }

    private static void mouseBuffersClear() {
        MouseInput input = new MouseInput();
        input.press(10, 10);
        input.move(20, 20);
        input.release(30, 30);
        input.clearBuffers();

        check(input.consumeMovementPoints().isEmpty(), "titik tebasan harus kosong");
        check(input.consumeHoverMovementPoints().isEmpty(), "titik hover harus kosong");
        check(!input.consumeNewStroke(), "flag tebasan baru harus bersih");
    }

    private static void toughFruitHitEvent() {
        GameSession session = newSession();
        com.nadhirfarhansuseno.kajitsuokirumono.core.entities.ToughFruit tough =
                new com.nadhirfarhansuseno.kajitsuokirumono.core.entities.ToughFruit(500, 300, 0, 0, 45, "Tough Fruit", Color.GRAY, 3);
        session.addFruit(tough);

        session.processSlicingPoints(pts(400, 300, 600, 300), true, true);

        var hits = session.consumeHitEvents();
        check(!tough.isSliced(), "tough fruit 3 durability tidak boleh terbelah oleh 1 hit");
        check(hits.size() == 1 && hits.get(0).armored(), "harus ada tepat 1 event hit armored");
        check(tough.getDurability() == 2 && tough.getMaxDurability() == 3, "durability 2 dari 3");
    }

    private static void redBombExplodesThenGameOver() {
        GameSession session = newSession();
        Bomb bomb = new Bomb(300, 300, 0, 0, 25, true);
        session.addFruit(bomb);

        session.processSlicingPoints(pts(200, 300, 400, 300), true, true);

        check(bomb.isSliced(), "bom merah harus ditandai meledak agar efeknya tampil");
        check(session.isGameOver(), "bom merah = game over");
    }

    private static void audioIsSafe() {
        com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.init();
        com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.setSfxVolume(150);
        check(com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.getSfxVolume() == 100, "volume dipotong ke 100");
        for (var sfx : com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.Sfx.values()) {
            com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.play(sfx);
        }
        com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.startMusic();
        com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.shutdown();
    }

    private static GameBackend backendIn(Path dir) {
        return new GameBackend(
                new PropertiesProfileRepository(dir.resolve("save.properties")),
                new CsvGameHistoryRepository(dir.resolve("history.csv"))
        );
    }

    private static void backendDefaults() throws Exception {
        GameBackend backend = backendIn(tempDir());

        check(backend.getCoinManager().getTotalCoins() == 0, "koin awal 0");
        check(backend.getPlayerStats().getDurability() == 5, "durability awal 5");
        check(backend.getPlayerStats().getSpeed() == 5, "speed awal 5");
        check(backend.scores().getHighScore() == 0, "high score awal 0");
    }

    private static void backendScoresPersist() throws Exception {
        Path dir = tempDir();
        GameBackend backend = backendIn(dir);

        check(backend.finishGame(new GameResult(100, 10, 30)), "100 harus rekor baru");
        check(!backend.finishGame(new GameResult(50, 5, 20)), "50 bukan rekor");
        check(!backend.finishGame(new GameResult(100, 5, 20)), "skor sama bukan rekor baru");

        GameBackend reloaded = backendIn(dir);
        check(reloaded.scores().getHighScore() == 100, "rekor harus bertahan setelah reload");
        check(reloaded.scores().getGamesPlayed() == 3, "jumlah permainan harus 3");

        List<GameResult> recent = reloaded.scores().getRecentGames(2);
        check(recent.size() == 2, "riwayat terbaru 2 entri");
        check(recent.get(0).getScore() == 100 && recent.get(1).getScore() == 50, "urutan terbaru lebih dulu");
    }

    private static void giveCoins(GameBackend backend, int amount) {
        backend.getCoinManager().addCoins(amount);
        backend.getCoinManager().bankCoins();
    }

    private static void backendShopPersists() throws Exception {
        Path dir = tempDir();
        GameBackend backend = backendIn(dir);
        giveCoins(backend, 1000);

        check(backend.shop().getSpeedUpgradePrice() == 100, "harga upgrade pertama 100");
        check(backend.shop().buySpeedUpgrade() == PurchaseResult.SUCCESS, "beli speed berhasil");
        check(backend.shop().getSpeedUpgradePrice() == 150, "harga naik 50");

        GameBackend reloaded = backendIn(dir);
        check(reloaded.getPlayerStats().getSpeed() == 6, "speed 6 tersimpan");
        check(reloaded.getCoinManager().getTotalCoins() == 900, "sisa koin 900 tersimpan");
    }

    private static void backendPotionsPersist() throws Exception {
        Path dir = tempDir();
        GameBackend backend = backendIn(dir);
        giveCoins(backend, 5000);

        check(backend.shop().buyPotion(PotionType.FREEZE) == PurchaseResult.SUCCESS, "beli freeze");
        check(backend.shop().buyPotion(PotionType.FREEZE) == PurchaseResult.SUCCESS, "beli freeze ke-2");

        GameBackend reloaded = backendIn(dir);
        check(reloaded.getInventoryManager().getPotionCount(PotionType.FREEZE) == 2, "2 potion tersimpan setelah restart");

        for (int i = 0; i < 3; i++) {
            check(reloaded.shop().buyPotion(PotionType.FREEZE) == PurchaseResult.SUCCESS, "isi sampai penuh");
        }
        check(reloaded.shop().buyPotion(PotionType.FREEZE) == PurchaseResult.INVENTORY_FULL, "kapasitas 5 harus menolak");
    }

    private static void backendShopRejections() throws Exception {
        GameBackend backend = backendIn(tempDir());

        check(backend.shop().buyDurabilityUpgrade() == PurchaseResult.INSUFFICIENT_COINS, "koin kurang");
        check(backend.shop().buyPotion(null) == PurchaseResult.INVALID_ITEM, "item null ditolak");

        backend.getPlayerStats().restore(10, 10);
        giveCoins(backend, 9999);
        check(backend.shop().buySpeedUpgrade() == PurchaseResult.MAX_LEVEL_REACHED, "level maksimum");
        check(backend.getCoinManager().getTotalCoins() == 9999, "koin tidak boleh terpotong saat ditolak");
    }

    private static void backendDegradedStatsPersist() throws Exception {
        Path dir = tempDir();
        GameBackend backend = backendIn(dir);
        backend.getPlayerStats().restore(3, 2);
        backend.save();

        GameBackend reloaded = backendIn(dir);
        check(reloaded.getPlayerStats().getDurability() == 3, "durability 3 harus dipulihkan persis");
        check(reloaded.getPlayerStats().getSpeed() == 2, "speed 2 harus dipulihkan persis");
    }

    private static void backendCorruptAndLegacy() throws Exception {
        Path dir = tempDir();
        Path save = dir.resolve("save.properties");

        Files.writeString(save, "totalCoins=-5\ndurability=99\nspeed=abc\nhighScore=77\n");
        GameBackend backend = backendIn(dir);
        check(backend.getCoinManager().getTotalCoins() == 0, "koin negatif dipotong ke 0");
        check(backend.getPlayerStats().getDurability() == 10, "durability 99 dipotong ke 10");
        check(backend.getPlayerStats().getSpeed() == 5, "speed tidak valid -> default 5");
        check(backend.scores().getHighScore() == 77, "format lama tetap terbaca");

        Files.write(save, new byte[]{(byte) 0x5C, 0x75, 0x5A});
        GameBackend broken = backendIn(dir);
        check(broken.scores().getHighScore() == 0, "file rusak -> profil baru, tidak crash");
    }

    private static void backendHistoryCap() throws Exception {
        Path dir = tempDir();
        CsvGameHistoryRepository repo = new CsvGameHistoryRepository(dir.resolve("history.csv"));

        for (int i = 1; i <= 250; i++) {
            repo.append(new GameResult(i, 0, 1));
        }

        Files.writeString(dir.resolve("history.csv"), "sampah\n", java.nio.file.StandardOpenOption.APPEND);

        List<GameResult> all = repo.loadAll();
        check(all.size() == CsvGameHistoryRepository.MAX_ENTRIES, "riwayat dibatasi " + CsvGameHistoryRepository.MAX_ENTRIES + ", dapat " + all.size());
        check(all.get(0).getScore() == 51, "entri tertua yang tersisa harus 51");
        check(all.get(all.size() - 1).getScore() == 250, "entri terbaru harus 250");

        try (Stream<Path> files = Files.list(dir)) {
            check(files.noneMatch(p -> p.toString().endsWith(".tmp")), "tidak boleh ada file .tmp tertinggal");
        }
    }

    private static void backendSettingsPersist() throws Exception {
        Path dir = tempDir();
        GameBackend backend = backendIn(dir);

        check(backend.settings().getSfxVolume() == 70 && backend.settings().getMusicVolume() == 35, "volume awal 70/35");

        backend.settings().setVolumes(250, -20);
        check(backend.settings().getSfxVolume() == 100 && backend.settings().getMusicVolume() == 0, "volume dipotong 0..100");

        backend.settings().setVolumes(40, 90);
        GameBackend reloaded = backendIn(dir);
        check(reloaded.settings().getSfxVolume() == 40 && reloaded.settings().getMusicVolume() == 90, "volume tersimpan");
    }

    private interface TestBody {
        void run() throws Exception;
    }

    private static void run(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("  OK    " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("  GAGAL " + name + "\n        -> " + t.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static Path tempDir() throws Exception {
        return Files.createTempDirectory("kajitsu-test");
    }

    private static Path tempDirUnchecked() {
        try {
            return tempDir();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unused")
    private static void deleteRecursively(Path dir) throws Exception {
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
        }
    }
}
