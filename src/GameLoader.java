import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class GameLoader {
    private static final Gson GSON = new Gson();

    public static GameConfig load(Path file) throws IOException {
        GameConfig config;

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            config = GSON.fromJson(reader, GameConfig.class);
        } catch (JsonParseException exception) {
            throw new IOException("O arquivo JSON está malformado: " + file, exception);
        }

        validate(config);
        return config;
    }

    private static void validate(GameConfig config) throws IOException {
        if (config == null) {
            throw new IOException("O arquivo JSON está vazio ou não contém uma configuração.");
        }
        if (isBlank(config.name)) {
            throw new IOException("A configuração precisa ter um nome.");
        }
        if (config.board == null || config.board.rows <= 0 || config.board.columns <= 0) {
            throw new IOException("As linhas e colunas do tabuleiro precisam ser maiores que zero.");
        }
        if (config.players == null
                || config.players.count <= 0
                || config.players.symbols == null
                || config.players.symbols.length != config.players.count) {
            throw new IOException("A quantidade de jogadores deve corresponder à quantidade de símbolos.");
        }
        if (config.rules == null) {
            throw new IOException("A configuração precisa incluir regras.");
        }
        if (!"EMPTY_POSITION".equals(config.rules.placement)
            && !"GRAVITY_COLUMN".equals(config.rules.placement)) {
           throw new IOException(
            "Regra de posicionamento não reconhecida: "
                    + config.rules.placement);
        }
        if (config.rules.winCondition == null
                || !"ALIGNMENT".equals(config.rules.winCondition.type)
                || config.rules.winCondition.length <= 0) {
            throw new IOException("A condição de vitória deve ser ALIGNMENT com length maior que zero.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
