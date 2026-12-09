import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

class Player {
    private final String name;
    private final char symbol;

    Player(String name, char symbol) {
        this.name = name;
        this.symbol = symbol;
    }

    String getName() {
        return name;
    }

    char getSymbol() {
        return symbol;
    }
}

class Board {
    private final int rows;
    private final int columns;
    private final int winLength;
    private final char[][] cells;

    Board(int rows, int columns, int winLength) {
        this.rows = rows;
        this.columns = columns;
        this.winLength = winLength;
        this.cells = new char[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                cells[row][column] = ' ';
            }
        }
    }

    int getRows() {
        return rows;
    }

    int getColumns() {
        return columns;
    }

    boolean place(int row, int column, char symbol) {
        if (row < 0 || row >= rows
                || column < 0 || column >= columns
                || cells[row][column] != ' ') {
            return false;
        }

        cells[row][column] = symbol;
        return true;
    }

    boolean drop(int column, char symbol) {
        if (column < 0 || column >= columns) {
            return false;
        }

        for (int row = rows - 1; row >= 0; row--) {
            if (cells[row][column] == ' ') {
                cells[row][column] = symbol;
                return true;
            }
        }

        return false;
    }

    boolean hasWon(char symbol) {
        int[][] directions = {
                {0, 1},   // horizontal
                {1, 0},   // vertical
                {1, 1},   // diagonal descendente
                {1, -1}   // diagonal ascendente
        };

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (cells[row][column] != symbol) {
                    continue;
                }

                for (int[] direction : directions) {
                    int endRow = row + (winLength - 1) * direction[0];
                    int endColumn = column + (winLength - 1) * direction[1];

                    if (endRow < 0 || endRow >= rows
                            || endColumn < 0 || endColumn >= columns) {
                        continue;
                    }

                    boolean aligned = true;

                    for (int step = 1; step < winLength; step++) {
                        int nextRow = row + step * direction[0];
                        int nextColumn = column + step * direction[1];

                        if (cells[nextRow][nextColumn] != symbol) {
                            aligned = false;
                            break;
                        }
                    }

                    if (aligned) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    boolean isFull() {
        for (char[] row : cells) {
            for (char cell : row) {
                if (cell == ' ') {
                    return false;
                }
            }
        }

        return true;
    }

    void print() {
        System.out.println();

        System.out.print("   ");
        for (int column = 1; column <= columns; column++) {
            System.out.printf("%3d ", column);
        }
        System.out.println();

        for (int row = 0; row < rows; row++) {
            System.out.printf("%2d ", row + 1);

            for (int column = 0; column < columns; column++) {
                System.out.printf("| %c ", cells[row][column]);
            }

            System.out.println("|");
        }

        System.out.print("   ");
        for (int column = 0; column < columns; column++) {
            System.out.print("+---");
        }
        System.out.println("+");
        System.out.println();
    }
}

class Game {
    private final Scanner scanner = new Scanner(System.in);
    private final Board board;
    private final Player[] players;
    private final String gameName;
    private final String placement;
    private final int rows;
    private final int columns;
    private int currentPlayer = 0;

    Game(GameConfig config) {
        if (config.players.count != 2) {
            throw new IllegalArgumentException(
                    "Este jogo precisa ter exatamente dois jogadores.");
        }

        this.gameName = config.name;
        this.placement = config.rules.placement;
        this.rows = config.board.rows;
        this.columns = config.board.columns;

        this.board = new Board(
                rows,
                columns,
                config.rules.winCondition.length);

        this.players = new Player[2];

        for (int i = 0; i < players.length; i++) {
            String symbol = config.players.symbols[i];

            if (symbol == null || symbol.length() != 1) {
                throw new IllegalArgumentException(
                        "Cada símbolo deve ter exatamente um caractere.");
            }

            players[i] = new Player(
                    "Jogador " + (i + 1),
                    symbol.charAt(0));
        }
    }

    void run() {
        System.out.println("=== " + gameName.toUpperCase() + " ===");

        while (true) {
            board.print();

            Player player = players[currentPlayer];
            boolean validMove;

            if ("EMPTY_POSITION".equals(placement)) {
                System.out.printf(
                        "%s (%c), escolha uma linha e uma coluna.%n",
                        player.getName(),
                        player.getSymbol());

                Integer row = readNumber("Linha (1-" + rows + "): ", rows);
                if (row == null) {
                    System.out.println("Entrada encerrada. Partida finalizada.");
                    return;
                }

                Integer column = readNumber(
                        "Coluna (1-" + columns + "): ",
                        columns);

                if (column == null) {
                    System.out.println("Entrada encerrada. Partida finalizada.");
                    return;
                }

                validMove = board.place(
                        row - 1,
                        column - 1,
                        player.getSymbol());

                if (!validMove) {
                    System.out.println(
                            "Essa posição está ocupada. Escolha outra.");
                    continue;
                }

            } else if ("GRAVITY_COLUMN".equals(placement)) {
                System.out.printf(
                        "%s (%c), escolha uma coluna (1-%d).%n",
                        player.getName(),
                        player.getSymbol(),
                        columns);

                Integer column = readNumber(
                        "Coluna: ",
                        columns);

                if (column == null) {
                    System.out.println("Entrada encerrada. Partida finalizada.");
                    return;
                }

                validMove = board.drop(
                        column - 1,
                        player.getSymbol());

                if (!validMove) {
                    System.out.println(
                            "Essa coluna está cheia. Escolha outra.");
                    continue;
                }

            } else {
                System.out.println(
                        "Modo de posicionamento não reconhecido: " + placement);
                return;
            }

            if (board.hasWon(player.getSymbol())) {
                board.print();
                System.out.printf(
                        "%s (%c) venceu!%n",
                        player.getName(),
                        player.getSymbol());
                return;
            }

            if (board.isFull()) {
                board.print();
                System.out.println("Empate! O tabuleiro está cheio.");
                return;
            }

            currentPlayer = (currentPlayer + 1) % players.length;
        }
    }

    private Integer readNumber(String prompt, int maximum) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                return null;
            }

            String input = scanner.nextLine().trim();

            try {
                int number = Integer.parseInt(input);

                if (number >= 1 && number <= maximum) {
                    return number;
                }

                System.out.printf(
                        "Digite um número entre 1 e %d.%n",
                        maximum);
            } catch (NumberFormatException exception) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }
}
public class Main {
    public static void main(String[] args) {
        try {
            Path configPath = args.length > 0
                    ? Path.of(args[0])
                    : Path.of("games", "jogo-da-velha.json");

            GameConfig config = GameLoader.load(configPath);        
            
            System.out.println("Configuração carregada: " + config.name);
            System.out.println(
                    "Jogadores: "
                            + java.util.Arrays.toString(config.players.symbols));

            new Game(config).run();
        } catch (IOException | RuntimeException exception) {
            System.err.println(
                    "Erro ao iniciar o jogo: " + exception.getMessage());
        }
    }
}
