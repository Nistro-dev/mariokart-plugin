package fr.nistro.mariokart.managers;
import fr.nistro.mariokart.MarioKartPlugin;
import fr.nistro.mariokart.gui.TrackManagementGUI;
import fr.nistro.mariokart.models.Track;
import fr.nistro.mariokart.utils.MessageUtils;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
public class ChatInputManager {
    public enum InputType {
        LAPS("Nombre de tours"),
        TIME_LIMIT("Temps limite"),
        DESCRIPTION("Description");
        private final String displayName;
        InputType(String displayName) {
            this.displayName = displayName;
        }
        public String getDisplayName() {
            return displayName;
        }
    }
    private final MarioKartPlugin plugin;
    private final Map<UUID, PendingInput> pendingInputs;
    public ChatInputManager(MarioKartPlugin plugin) {
        this.plugin = plugin;
        this.pendingInputs = new HashMap<>();
    }
    public void startInput(Player player, Track track, InputType inputType) {
        UUID playerId = player.getUniqueId();
        pendingInputs.put(playerId, new PendingInput(track, inputType));
        player.closeInventory();
        switch (inputType) {
            case LAPS:
                MessageUtils.sendInfo(player, "§7Tapez le nombre de tours (1-20) dans le chat :");
                MessageUtils.sendInfo(player, "§7Ou tapez '§eannuler§7' pour annuler");
                break;
            case TIME_LIMIT:
                MessageUtils.sendInfo(player, "§7Tapez le temps limite en minutes (0 = illimité, 1-120) :");
                MessageUtils.sendInfo(player, "§7Ou tapez '§eannuler§7' pour annuler");
                break;
            case DESCRIPTION:
                MessageUtils.sendInfo(player, "§7Tapez la description de la piste dans le chat :");
                MessageUtils.sendInfo(player, "§7Ou tapez '§eannuler§7' pour annuler");
                break;
        }
    }
    public boolean handleChatInput(Player player, String message) {
        UUID playerId = player.getUniqueId();
        PendingInput pendingInput = pendingInputs.get(playerId);
        if (pendingInput == null) {
            return false; 
        }
        if (message.equalsIgnoreCase("annuler")) {
            pendingInputs.remove(playerId);
            MessageUtils.sendInfo(player, "§7Saisie annulée");
            plugin.getTrackManagementGUI().openTrackEditGUI(player, pendingInput.getTrack());
            return true;
        }
        boolean success = processInput(player, pendingInput, message);
        pendingInputs.remove(playerId);
        if (success) {
            Track updatedTrack = pendingInput.getTrack();
            plugin.getTrackManagementGUI().openTrackEditGUI(player, updatedTrack);
        }
        return true;
    }
    private boolean processInput(Player player, PendingInput pendingInput, String input) {
        Track track = pendingInput.getTrack();
        InputType inputType = pendingInput.getInputType();
        switch (inputType) {
            case LAPS:
                return processLapsInput(player, track, input);
            case TIME_LIMIT:
                return processTimeLimitInput(player, track, input);
            case DESCRIPTION:
                return processDescriptionInput(player, track, input);
            default:
                return false;
        }
    }
    private boolean processLapsInput(Player player, Track track, String input) {
        try {
            int laps = Integer.parseInt(input);
            if (laps < 1 || laps > 20) {
                MessageUtils.sendError(player, "❌ Le nombre de tours doit être entre 1 et 20 !");
                return false;
            }
            track.setLaps(laps);
            MessageUtils.sendSuccess(player, "✅ Nombre de tours défini : " + laps);
            return true;
        } catch (NumberFormatException e) {
            MessageUtils.sendError(player, "❌ Veuillez entrer un nombre valide !");
            return false;
        }
    }
    private boolean processTimeLimitInput(Player player, Track track, String input) {
        try {
            int timeLimit = Integer.parseInt(input);
            if (timeLimit < 0 || timeLimit > 120) {
                MessageUtils.sendError(player, "❌ Le temps limite doit être entre 0 (illimité) et 120 minutes !");
                return false;
            }
            track.setTimeLimit(timeLimit);
            if (timeLimit == 0) {
                MessageUtils.sendSuccess(player, "✅ Temps limite : Illimité");
            } else {
                MessageUtils.sendSuccess(player, "✅ Temps limite : " + timeLimit + " minutes");
            }
            return true;
        } catch (NumberFormatException e) {
            MessageUtils.sendError(player, "❌ Veuillez entrer un nombre valide !");
            return false;
        }
    }
    private boolean processDescriptionInput(Player player, Track track, String input) {
        if (input.length() > 100) {
            MessageUtils.sendError(player, "❌ La description ne peut pas dépasser 100 caractères !");
            return false;
        }
        track.setDescription(input);
        MessageUtils.sendSuccess(player, "✅ Description mise à jour : " + input);
        return true;
    }
    public boolean hasPendingInput(Player player) {
        return pendingInputs.containsKey(player.getUniqueId());
    }
    public void cancelInput(Player player) {
        pendingInputs.remove(player.getUniqueId());
    }
    private static class PendingInput {
        private final Track track;
        private final InputType inputType;
        public PendingInput(Track track, InputType inputType) {
            this.track = track;
            this.inputType = inputType;
        }
        public Track getTrack() {
            return track;
        }
        public InputType getInputType() {
            return inputType;
        }
    }
}
