package fightfriends.ui;

import fightfriends.Collectible;
import fightfriends.World;
import fightfriends.areas.Area;
import fightfriends.characters.Character;
import fightfriends.characters.Player;
import fightfriends.observers.Observer;
import fightfriends.friends.Friend;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** A Swing map beside the terminal, using the same observer interface as battles. */
public class WorldMapObserver implements Observer {
    private final World world;
    private JFrame window;
    private JPanel map;
    private JLabel status;
    private JTextArea details;
    private JTextArea party;
    private int selectedX = -1;
    private int selectedY = -1;
    private boolean closed;

    public WorldMapObserver(World world) {
        this.world = world;
    }

    @Override
    public void update(String event) {
        // Read the world on the game thread; Swing only receives display snapshots.
        Player player = world.getPlayer();
        World.Position position = world.findLocationOf(player);
        List<List<Area>> grid = world.getAreaGrid();
        List<String> labels = new ArrayList<>();
        List<String> descriptions = new ArrayList<>();
        List<Color> colors = new ArrayList<>();
        List<Boolean> current = new ArrayList<>();
        int columns = 0;
        for (List<Area> row : grid) {
            columns = Math.max(columns, row.size());
        }
        for (int y = 0; y < grid.size(); y++) {
            for (int x = 0; x < columns; x++) {
                Area area = x < grid.get(y).size() ? grid.get(y).get(x) : null;
                boolean here = position != null && position.xPos() == x && position.yPos() == y;
                current.add(here);
                if (area == null) {
                    labels.add("");
                    descriptions.add("No area");
                    colors.add(Color.WHITE);
                    continue;
                }
                labels.add("<html><div style=\"text-align:center;width:100px\">"
                        + "<b>" + area.getName().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                        + "</b><br>" + area.getBiome() + "<br>" + x + ", " + y
                        + "<br>" + (here ? "YOU" : player != null && player.hasVisited(area) ? "Visited" : "Unvisited")
                        + "</div></html>");
                StringBuilder description = new StringBuilder(area.getName()).append("\n")
                        .append(area.getBiome()).append(" at (").append(x).append(", ").append(y).append(")\n\nCharacters:\n");
                for (Character character : world.getCharactersAt(x, y)) {
                    description.append("  ").append(character.getName())
                            .append(character.isPlayer() ? " (you)" : character.isMerchant() ? " (merchant)" : " (trainer)").append("\n");
                }
                description.append("\nCollectibles:\n");
                for (Collectible item : area.getCollectibles()) {
                    description.append("  ").append(item).append("\n");
                }
                descriptions.add(description.toString());
                colors.add(biomeColor(area.getBiome()));
            }
        }
        String heading = event + (player == null ? "" : String.format("  |  %s  |  HP %.1f  |  Gold $%.2f",
                player.getName(), player.getHealthPoints(), player.getGoldBalance()));
        StringBuilder partyText = new StringBuilder();
        if (player == null || player.getFriends().isEmpty()) {
            partyText.append("No friends yet.\nExplore and TAKE a wild friend to add it to your party.");
        } else {
            for (Friend friend : player.getFriends()) {
                partyText.append(friend.getName()).append(" — ").append(friend.getSpecies())
                        .append(" (level ").append(friend.getLevel()).append(")\n")
                        .append(String.format("HP: %.1f / %.1f%s\n", friend.getHealth(), friend.getMaxHealth(),
                                friend.getHealth() <= 0 ? " — Knocked out" : ""))
                        .append(String.format("Attack: %.1f   Speed: %.1f\n", friend.getAttack(), friend.getSpeed()))
                        .append("XP: ").append(friend.getExperiencePoints()).append(" / ")
                        .append(friend.getExperiencePointsNeededToLevelUp()).append("\n");
                if (friend.getAttackBoostPercent() > 0) {
                    partyText.append(String.format("Next battle: +%.1f%% attack\n", friend.getAttackBoostPercent()));
                }
                partyText.append("\n");
            }
        }
        String friends = partyText.toString();
        int width = columns;
        int rows = grid.size();
        SwingUtilities.invokeLater(() -> showSnapshot(heading, friends, width, rows, labels, descriptions, colors, current));
    }

    private Color biomeColor(String biome) {
        return switch (biome) {
            case "Forest" -> new Color(184, 218, 179);
            case "Desert" -> new Color(242, 218, 163);
            case "Tundra" -> new Color(207, 228, 241);
            case "Village" -> new Color(225, 204, 239);
            default -> Color.LIGHT_GRAY;
        };
    }

    private void showSnapshot(String heading, String friends, int columns, int rows, List<String> labels,
                              List<String> descriptions, List<Color> colors, List<Boolean> current) {
        if (closed) {
            return;
        }
        if (window == null) {
            window = new JFrame("Fight Friends — World Map");
            window.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            window.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent event) {
                    closed = true;
                }
            });
            status = new JLabel();
            status.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            map = new JPanel();
            details = new JTextArea(10, 24);
            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            details.setMargin(new Insets(12, 12, 12, 12));
            window.add(status, BorderLayout.NORTH);
            window.add(new JScrollPane(map), BorderLayout.CENTER);
            party = new JTextArea(12, 24);
            party.setEditable(false);
            party.setLineWrap(true);
            party.setWrapStyleWord(true);
            party.setMargin(new Insets(12, 12, 12, 12));
            JScrollPane areaPane = new JScrollPane(details);
            areaPane.setBorder(BorderFactory.createTitledBorder("Selected area"));
            JScrollPane partyPane = new JScrollPane(party);
            partyPane.setBorder(BorderFactory.createTitledBorder("Your friends"));
            JSplitPane sidebar = new JSplitPane(JSplitPane.VERTICAL_SPLIT, areaPane, partyPane);
            sidebar.setResizeWeight(0.45);
            sidebar.setPreferredSize(new Dimension(300, 700));
            window.add(sidebar, BorderLayout.EAST);
            JLabel help = new JLabel("  Click a tile to inspect it. Choose actions in the terminal. Blue border = you.  ");
            help.setBorder(BorderFactory.createEmptyBorder(10, 4, 10, 4));
            window.add(help, BorderLayout.SOUTH);
            window.setSize(1150, 820);
            window.setLocationByPlatform(true);
            window.setVisible(true);
        }
        status.setText(heading);
        party.setText(friends);
        party.setCaretPosition(0);
        map.removeAll();
        map.setLayout(new GridLayout(Math.max(1, rows), Math.max(1, columns), 3, 3));
        map.setPreferredSize(new Dimension(Math.max(1, columns) * 140, Math.max(1, rows) * 95));
        for (int i = 0; i < labels.size(); i++) {
            int x = i % columns;
            int y = i / columns;
            String description = descriptions.get(i);
            JButton tile = new JButton(labels.get(i));
            tile.setOpaque(true);
            tile.setBackground(colors.get(i));
            tile.setForeground(Color.BLACK);
            tile.setMargin(new Insets(2, 2, 2, 2));
            tile.setBorder(BorderFactory.createLineBorder(current.get(i) ? new Color(30, 80, 200) : Color.GRAY,
                    current.get(i) ? 4 : 1));
            tile.addActionListener(event -> {
                selectedX = x;
                selectedY = y;
                details.setText(description);
                details.setCaretPosition(0);
            });
            if ((selectedX == x && selectedY == y) || (selectedX < 0 && current.get(i))) {
                details.setText(description);
                details.setCaretPosition(0);
            }
            map.add(tile);
        }
        map.revalidate();
        map.repaint();
    }

    public void close() {
        SwingUtilities.invokeLater(() -> {
            closed = true;
            if (window != null) {
                window.dispose();
            }
        });
    }
}
