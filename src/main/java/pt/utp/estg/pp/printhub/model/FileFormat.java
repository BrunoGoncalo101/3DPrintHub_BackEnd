package pt.utp.estg.pp.printhub.model;

/**
 * Enumeração dos formatos de ficheiro 3D suportados pela plataforma (STL, OBJ e 3MF).
 */
public enum FileFormat {
    STL("STL"),
    OBJ("OBJ"),
    MF3("3MF");

    private final String dbValue;

    FileFormat(String dbValue) {
        this.dbValue = dbValue;
    }

    /**
     * Devolve o valor textual armazenado na base de dados correspondente ao formato.
     *
     * @return representação textual do formato (ex.: {@code "STL"}, {@code "3MF"})
     */
    public String getDbValue() {
        return dbValue;
    }

    /**
     * Converte o valor lido da base de dados na constante {@link FileFormat} correspondente.
     *
     * @param dbValue valor armazenado na coluna da base de dados
     * @return constante {@link FileFormat} correspondente
     * @throws IllegalArgumentException caso o formato seja desconhecido
     */
    public static FileFormat fromDbValue(String dbValue) {
        for (FileFormat format : values()) {
            if (format.dbValue.equals(dbValue)) {
                return format;
            }
        }
        throw new IllegalArgumentException("Unknown format: " + dbValue);
    }

    /**
     * Identifica o formato de ficheiro 3D a partir da extensão do nome original do ficheiro.
     *
     * @param fileName nome completo do ficheiro (ex.: {@code "suporte.stl"})
     * @return constante {@link FileFormat} correspondente ou {@code null} se a extensão não for suportada
     */
    public static FileFormat fromFileName(String fileName) {
        if (fileName == null) {
            return null;
        }
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            return null;
        }
        String extension = fileName.substring(dotIndex + 1);
        for (FileFormat format : values()) {
            if (format.dbValue.equalsIgnoreCase(extension)) {
                return format;
            }
        }
        return null;
    }
}