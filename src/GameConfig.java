public class GameConfig {
    public String name;
    public BoardConfig board;
    public PlayersConfig players;
    public RulesConfig rules;

    public static class BoardConfig {
        public int rows;
        public int columns;
    }

    public static class PlayersConfig {
        public int count;
        public String[] symbols;
    }

    public static class RulesConfig {
        public String placement;
        public WinConditionConfig winCondition;
    }

    public static class WinConditionConfig {
        public String type;
        public int length;
    }
}
