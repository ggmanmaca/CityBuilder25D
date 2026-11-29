package com.citybuilder;
import java.io.*; import java.net.*; import java.util.*; import java.nio.file.*;
public class NetMultiplayer {
    public static volatile boolean active = false;
    public static volatile String peerInfo = "Offline", myId = "Player" + (100 + new Random().nextInt(900));
    private static volatile PrintWriter out;
    public static final Path SRV_FILE = Paths.get(System.getProperty("user.home"), ".citybuilder25d.servers");
    public static List<String> getServers() {
        try { if (Files.exists(SRV_FILE)) return new ArrayList<>(Files.readAllLines(SRV_FILE)); } catch (Exception ignored) {}
        return new ArrayList<>(List.of("Localhost (Мой ПК);127.0.0.1:25565"));
    }
    public static void addServer(String entry) {
        try { List<String> l = getServers(); l.add(entry); Files.write(SRV_FILE, l); } catch (Exception ignored) {}
    }
    public static void joinHost(String addr, WorldMap w) {
        new Thread(() -> {
            try {
                List<String> hp = Arrays.asList(addr.trim().split(":"));
                String ip = hp.get(0); int port = hp.size() > 1 ? Integer.parseInt(hp.get(1)) : 25565;
                Socket s = new Socket(ip, port); active = true; peerInfo = "Connected: " + ip;
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                out = new PrintWriter(s.getOutputStream(), true);
                String line;
                while ((line = in.readLine()) != null) {
                    List<String> p = Arrays.asList(line.split(";"));
                    if (p.get(0).equals("ONLINE")) peerInfo = "Сервер онлайн | Игроков: " + p.get(1);
                    else if (p.get(0).equals("GIFT") && p.size() >= 4 && !p.get(1).equals(myId)) {
                        int amt = Integer.parseInt(p.get(3));
                        if (p.get(2).equals("GOLD")) w.res.gold += amt;
                        else if (p.get(2).equals("WOOD")) w.res.wood += amt;
                        w.lastEventMessage = Lang.t("Подарок с сервера: +" + amt + " " + p.get(2), "Server gift: +" + amt + " " + p.get(2));
                    }
                }
            } catch (Exception e) { peerInfo = "Err: " + e.getMessage(); active = false; }
        }).start();
    }
    public static void sendGift(String type, int amt) { if (out != null) out.println("GIFT;" + myId + ";" + type + ";" + amt); }
}