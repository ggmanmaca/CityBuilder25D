package com.citybuilder;
import java.io.*; import java.net.*; import java.util.*; import java.util.concurrent.*;
public class DedicatedServer {
    private static final List<PrintWriter> clients = new CopyOnWriteArrayList<>();
    public static void startAsync(int port) { Thread t = new Thread(() -> run(port)); t.setDaemon(true); t.start(); }
    public static void run(int port) {
        System.out.println("CityBuilder 2.5D Community Server started on port " + port);
        try (ServerSocket ss = new ServerSocket(port)) {
            while (true) { Socket s = ss.accept(); new Thread(() -> handle(s)).start(); }
        } catch (Exception e) { System.out.println("Server error: " + e.getMessage()); }
    }
    private static void handle(Socket s) {
        PrintWriter out = null;
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
            out = new PrintWriter(s.getOutputStream(), true);
            clients.add(out); broadcast("ONLINE;" + clients.size());
            String line; while ((line = in.readLine()) != null) broadcast(line);
        } catch (Exception ignored) {} finally { if (out != null) clients.remove(out); broadcast("ONLINE;" + clients.size()); }
    }
    private static void broadcast(String msg) { for (PrintWriter pw : clients) pw.println(msg); }
}