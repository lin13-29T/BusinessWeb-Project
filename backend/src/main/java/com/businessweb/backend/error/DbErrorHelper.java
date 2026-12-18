package com.businessweb.backend.error;

public final class DbErrorHelper {

    private DbErrorHelper() {}

    public static String mensajeCompleto(Throwable t) {
        StringBuilder sb = new StringBuilder();
        Throwable cur = t;
        int depth = 0;
        while (cur != null && depth < 10) {
            if (cur.getMessage() != null) sb.append(cur.getMessage()).append(' ');
            cur = cur.getCause();
            depth++;
        }
        return sb.toString().toLowerCase();
    }

    public static boolean esDuplicado(String msg) {
        return msg.contains("duplicate")
            || msg.contains("unique")
            || msg.contains("llave duplicada")
            || msg.contains("restricción de unicidad")
            || msg.contains("ya existe");
    }

    public static boolean esForeignKey(String msg) {
        return msg.contains("foreign key")
            || msg.contains("llave foránea")
            || msg.contains("fk_")
            || msg.contains("viola la llave");
    }

    public static boolean esNotNull(String msg) {
        return msg.contains("not-null")
            || msg.contains("not null")
            || msg.contains("null value")
            || msg.contains("valor nulo");
    }
}