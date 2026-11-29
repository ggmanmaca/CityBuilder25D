package com.citybuilder;
import javax.swing.SwingUtilities; import java.util.*;
public class Main {
    public static void main(String... args) {
        List<String> a = Arrays.asList(args);
        if (a.contains("--server")) { DedicatedServer.run(a.size() > 1 ? Integer.parseInt(a.get(1)) : 25565); return; }
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }
}