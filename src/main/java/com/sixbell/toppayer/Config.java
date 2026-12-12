package com.sixbell.toppayer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("toppayer.json");

    /** Position as a fraction of the free screen space, so it stays put at any window size. */
    public double x = 1.0;
    public double y = 0.0;
    public double scale = 1.0;
    public boolean visible = true;
    public boolean background = true;
    /** false = biggest single payment wins, true = each person's payments are added up. */
    public boolean addUp = false;
    public List<String> patterns = new ArrayList<>(List.of(
            "{name} paid you {amount}",
            "{amount} has been received from {name}",
            "You have received {amount} from {name}",
            "You received {amount} from {name}"));

    public String topName = "";
    public double topAmount = 0;
    public Map<String, Double> totals = new HashMap<>();

    public void record(PaymentParser.Payment p) {
        double value = p.amount();
        if (addUp) value = totals.merge(p.name(), p.amount(), Double::sum);
        // The current leader paying again updates their number; anyone else must beat it.
        if (value > topAmount) {
            topName = p.name();
            topAmount = value;
        }
        save();
    }

    public void reset() {
        topName = "";
        topAmount = 0;
        totals.clear();
        save();
    }

    public static Config load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) return c;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[Top Payer] Could not read config: " + e);
        }
        Config c = new Config();
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[Top Payer] Could not save config: " + e);
        }
    }
}
