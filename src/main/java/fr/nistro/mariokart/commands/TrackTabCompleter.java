package fr.nistro.mariokart.commands;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.models.Track;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
public class TrackTabCompleter implements TabCompleter {
    private final MarioKartPlugin plugin;
    public TrackTabCompleter(MarioKartPlugin plugin) {
        this.plugin = plugin;
    }
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            List<String> subCommands = new ArrayList<>();
            subCommands.add("list");
            subCommands.add("info");
            subCommands.add("gui");
            if (sender.hasPermission("mariokart.admin")) {
                subCommands.add("admin");
            }
            String input = args[0].toLowerCase();
            completions = subCommands.stream()
                .filter(sub -> sub.toLowerCase().startsWith(input))
                .collect(Collectors.toList());
        } else if (args.length == 2) {
            String firstArg = args[0].toLowerCase();
            if (firstArg.equals("admin") && sender.hasPermission("mariokart.admin")) {
                List<String> adminCommands = new ArrayList<>();
                adminCommands.add("create");
                adminCommands.add("save");
                adminCommands.add("cancel");
                adminCommands.add("delete");
                adminCommands.add("status");
                adminCommands.add("edit");
                adminCommands.add("gui");
                adminCommands.add("cleanup");
                adminCommands.add("cleanupall");
                String input = args[1].toLowerCase();
                completions = adminCommands.stream()
                    .filter(sub -> sub.toLowerCase().startsWith(input))
                    .collect(Collectors.toList());
            } else if (firstArg.equals("info")) {
                List<String> trackNames = getTrackNames();
                String input = args[1].toLowerCase();
                completions = trackNames.stream()
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .collect(Collectors.toList());
            }
        } else if (args.length == 3) {
            String firstArg = args[0].toLowerCase();
            String secondArg = args[1].toLowerCase();
            if (firstArg.equals("admin") && sender.hasPermission("mariokart.admin")) {
                if (secondArg.equals("create") || secondArg.equals("edit") || secondArg.equals("delete")) {
                    List<String> trackNames = getTrackNames();
                    String input = args[2].toLowerCase();
                    completions = trackNames.stream()
                        .filter(name -> name.toLowerCase().startsWith(input))
                        .collect(Collectors.toList());
                }
            }
        }
        return completions;
    }
    private List<String> getTrackNames() {
        List<String> trackNames = new ArrayList<>();
        try (Connection connection = plugin.getDatabaseManager().getConnection()) {
            String sql = "SELECT name FROM tracks ORDER BY name";
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                trackNames.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Erreur lors du chargement des noms de pistes : " + e.getMessage());
        }
        return trackNames;
    }
}
