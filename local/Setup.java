import java.nio.file.*;
import java.security.*;
import java.util.*;

class Setup {
    private static final SecureRandom random = new SecureRandom();

    public static void main(String[] args) throws Exception {
        for (String path : List.of(".env", "local/private.pem", "local/public.pem")) {
            if (Files.exists(Path.of(path))) throw new FileAlreadyExistsException(path);
        }
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        var keys = generator.generateKeyPair();
        writePem("PRIVATE", keys.getPrivate());
        writePem("PUBLIC", keys.getPublic());

        String config = Files.readString(Path.of(".env.example"));
        for (String name : List.of("MYSQL_ROOT_PASSWORD", "DB_PASSWORD", "CHECKOUT_SECRET")) {
            byte[] bytes = new byte[32];
            random.nextBytes(bytes);
            config = config.replace(name + "=", name + "=" + HexFormat.of().formatHex(bytes));
        }
        Files.writeString(Path.of(".env"), config, StandardOpenOption.CREATE_NEW);
        System.out.println("Created .env and local key files. Keep them private.");
    }

    private static void writePem(String type, Key key) throws Exception {
        String body = Base64.getMimeEncoder().encodeToString(key.getEncoded());
        Path file = Path.of("local", type.toLowerCase(Locale.ROOT) + ".pem");
        Files.writeString(file, "-----BEGIN " + type + " KEY-----\n" + body +
                "\n-----END " + type + " KEY-----\n", StandardOpenOption.CREATE_NEW);
    }
}
