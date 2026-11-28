package com.citybuilder;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;

public class TrayHelper {
    public static void setup(JFrame frame) {
        // 1. Стандартный Java SystemTray (если поддерживается XEmbed)
        if (SystemTray.isSupported()) {
            try {
                BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = img.createGraphics();
                g.setColor(new Color(46, 160, 67));
                g.fillPolygon(new int[]{8, 15, 8, 1}, new int[]{1, 6, 11, 6}, 4);
                g.setColor(new Color(255, 193, 7));
                g.fillPolygon(new int[]{8, 12, 8, 4}, new int[]{3, 6, 9, 6}, 4);
                g.dispose();
                PopupMenu menu = new PopupMenu();
                MenuItem open = new MenuItem("Открыть " + Version.TITLE);
                open.addActionListener(e -> { frame.setVisible(true); frame.setState(Frame.NORMAL); frame.toFront(); });
                MenuItem exit = new MenuItem("Выход");
                exit.addActionListener(e -> System.exit(0));
                menu.add(open); menu.add(exit);
                TrayIcon icon = new TrayIcon(img, Version.TITLE, menu);
                icon.setImageAutoSize(true);
                SystemTray.getSystemTray().add(icon);
            } catch (Exception ignored) {}
        }
        // 2. Нативный GTK / AppIndicator мост для Linux Mint / Cinnamon / GNOME
        try {
            Path pyScript = Files.createTempFile("cb_tray_", ".py");
            String code = "import os, signal, gi\n" +
                "gi.require_version('Gtk', '3.0')\n" +
                "from gi.repository import Gtk, GLib\n" +
                "pid = " + ProcessHandle.current().pid() + "\n" +
                "def check_alive():\n" +
                "    try:\n" +
                "        os.kill(pid, 0)\n" +
                "        return True\n" +
                "    except OSError:\n" +
                "        Gtk.main_quit()\n" +
                "        return False\n" +
                "menu = Gtk.Menu()\n" +
                "item_quit = Gtk.MenuItem(label='Выход из CityBuilder 2.5D')\n" +
                "item_quit.connect('activate', lambda _: (os.kill(pid, signal.SIGTERM), Gtk.main_quit()))\n" +
                "menu.append(item_quit)\n" +
                "menu.show_all()\n" +
                "try:\n" +
                "    gi.require_version('AyatanaAppIndicator3', '0.1')\n" +
                "    from gi.repository import AyatanaAppIndicator3 as AppInd\n" +
                "    ind = AppInd.Indicator.new('citybuilder25d', 'applications-games', AppInd.IndicatorCategory.APPLICATION_STATUS)\n" +
                "    ind.set_status(AppInd.IndicatorStatus.ACTIVE)\n" +
                "    ind.set_menu(menu)\n" +
                "except Exception:\n" +
                "    icon = Gtk.StatusIcon.new_from_icon_name('applications-games')\n" +
                "    icon.set_tooltip_text('" + Version.TITLE + "')\n" +
                "    icon.connect('popup-menu', lambda ic, b, t: menu.popup(None, None, None, None, b, t))\n" +
                "GLib.timeout_add(1500, check_alive)\n" +
                "Gtk.main()\n";
            Files.writeString(pyScript, code);
            ProcessBuilder pb = new ProcessBuilder("python3", pyScript.toString());
            pb.start();
        } catch (Exception ignored) {}
    }
}
