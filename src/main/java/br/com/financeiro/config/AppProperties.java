package br.com.financeiro.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private final PathProps backup = new PathProps();
    private final PathProps reports = new PathProps();
    private final MysqlProps mysql = new MysqlProps();

    public PathProps getBackup() { return backup; }
    public PathProps getReports() { return reports; }
    public MysqlProps getMysql() { return mysql; }

    public static class PathProps {
        private String dir;
        public String getDir() { return dir; }
        public void setDir(String dir) { this.dir = dir; }
    }
    public static class MysqlProps {
        private String mysqldump;
        private String mysql;
        public String getMysqldump() { return mysqldump; }
        public void setMysqldump(String mysqldump) { this.mysqldump = mysqldump; }
        public String getMysql() { return mysql; }
        public void setMysql(String mysql) { this.mysql = mysql; }
    }
}
