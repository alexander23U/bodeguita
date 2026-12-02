package com.mibodeguita.api.config;

import org.hibernate.dialect.MariaDBDialect;

/**
 * Dialecto para el MariaDB que trae XAMPP (versión 10.4).
 * Hibernate 7 asume MariaDB 10.6+, que permite "ALTER TABLE IF EXISTS";
 * la versión de XAMPP no lo acepta, así que se desactiva esa sintaxis.
 * Con esto, ddl-auto=update puede agregar columnas nuevas sin errores.
 */
public class XamppMariaDBDialect extends MariaDBDialect {

    @Override
    public boolean supportsIfExistsAfterAlterTable() {
        return false;
    }
}
