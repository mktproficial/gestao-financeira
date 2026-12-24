package br.com.financeiro.backup;
import br.com.financeiro.auditoria.AuditoriaService;
import br.com.financeiro.common.BusinessException;
import br.com.financeiro.config.AppProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class BackupService {
    private final BackupHistoricoRepository repo;
    private final AuditoriaService auditoria;
    private final AppProperties props;

    @Value("${spring.datasource.url}") private String datasourceUrl;
    @Value("${spring.datasource.username}") private String dbUser;
    @Value("${spring.datasource.password:}") private String dbPassword;

    public BackupService(BackupHistoricoRepository repo, AuditoriaService auditoria, AppProperties props) {
        this.repo = repo; this.auditoria = auditoria; this.props = props;
    }

    public String getBackupDir() { return props.getBackup().getDir() == null ? "backups" : props.getBackup().getDir(); }

    @Transactional
    public BackupHistorico backupManual() { return executarBackup("MANUAL"); }

    @Transactional
    public BackupHistorico backupPreventivo() { return executarBackup("PREVENTIVO"); }

    private synchronized BackupHistorico executarBackup(String tipo) {
        if (datasourceUrl == null || !datasourceUrl.toLowerCase().startsWith("jdbc:mysql:")) {
            throw new BusinessException("Backup via mysqldump disponivel apenas para banco MySQL.");
        }
        try {
            Files.createDirectories(Path.of(getBackupDir()));
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String dbName = extrairDatabase(datasourceUrl);
            Path out = Path.of(getBackupDir(), "backup_" + dbName + "_" + ts + ".sql");
            String mysqldump = props.getMysql().getMysqldump() == null || props.getMysql().getMysqldump().isBlank() ? "mysqldump" : props.getMysql().getMysqldump();

            List<String> cmd = new ArrayList<>();
            cmd.add(mysqldump);
            cmd.add("--host=" + extrairHost(datasourceUrl));
            cmd.add("--port=" + extrairPort(datasourceUrl));
            cmd.add("--user=" + dbUser);
            if (dbPassword != null && !dbPassword.isEmpty()) cmd.add("--password=" + dbPassword);
            cmd.add("--routines"); cmd.add("--events"); cmd.add("--triggers");
            cmd.add("--single-transaction"); cmd.add("--quick");
            cmd.add("--default-character-set=utf8mb4");
            cmd.add("--result-file=" + out.toAbsolutePath());
            cmd.add(dbName);

            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            String output = new String(p.getInputStream().readAllBytes());
            boolean ok = p.waitFor(120, TimeUnit.SECONDS) && p.exitValue() == 0;

            BackupHistorico h = new BackupHistorico();
            h.setCaminhoArquivo(out.toAbsolutePath().toString());
            h.setTipo(tipo);
            h.setTamanhoBytes(Files.exists(out) ? Files.size(out) : 0L);
            h.setStatus(ok ? "SUCESSO" : "FALHA");
            h.setMensagem(ok ? "Backup criado com sucesso." : "Falha: " + truncate(output, 2000));
            h.setCriadoEm(LocalDateTime.now());
            repo.save(h);
            auditoria.registrar("BACKUP", h.getId(), "CRIACAO", null, "{\"arquivo\":\""+esc(out.getFileName().toString())+"\",\"status\":\""+h.getStatus()+"\"}", null);
            if (!ok) throw new BusinessException("Falha ao executar backup: " + truncate(output, 500));
            aplicarRetencao();
            return h;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            BackupHistorico h = new BackupHistorico();
            h.setCaminhoArquivo("-");
            h.setTipo(tipo);
            h.setStatus("FALHA");
            h.setMensagem("Erro: " + e.getMessage());
            h.setCriadoEm(LocalDateTime.now());
            repo.save(h);
            throw new BusinessException("Erro ao criar backup: " + e.getMessage());
        }
    }

    @Transactional
    public void restaurar(String caminhoArquivo, boolean confirmado) {
        if (!confirmado) throw new BusinessException("Restauração não confirmada.");
        Path in = resolverArquivoBackupSeguro(caminhoArquivo);
        if (!Files.exists(in)) throw new BusinessException("Arquivo de backup não encontrado.");
        if (!Files.isRegularFile(in)) throw new BusinessException("Caminho inválido.");
        if (!validarArquivo(in)) throw new BusinessException("Arquivo de backup inválido.");
        backupPreventivo();

        String mysql = props.getMysql().getMysql() == null || props.getMysql().getMysql().isBlank() ? "mysql" : props.getMysql().getMysql();
        String dbName = extrairDatabase(datasourceUrl);
        List<String> cmd = new ArrayList<>();
        cmd.add(mysql);
        cmd.add("--host=" + extrairHost(datasourceUrl));
        cmd.add("--port=" + extrairPort(datasourceUrl));
        cmd.add("--user=" + dbUser);
        if (dbPassword != null && !dbPassword.isEmpty()) cmd.add("--password=" + dbPassword);
        cmd.add("--default-character-set=utf8mb4");
        cmd.add(dbName);

        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            try (OutputStream os = p.getOutputStream(); InputStream fis = Files.newInputStream(in)) {
                fis.transferTo(os);
            }
            String output = new String(p.getInputStream().readAllBytes());
            boolean ok = p.waitFor(300, TimeUnit.SECONDS) && p.exitValue() == 0;
            if (!ok) throw new BusinessException("Falha ao restaurar backup: " + truncate(output, 500));
            auditoria.registrar("BACKUP", "-", "RESTAURACAO", null, "{\"arquivo\":\""+esc(in.getFileName().toString())+"\"}", "Restauração solicitada pelo usuário");
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Erro ao restaurar: " + e.getMessage());
        }
    }

    @Transactional
    public void restaurarPorId(String backupId, boolean confirmado, String confirmacaoTexto) {
        if (!confirmado) throw new BusinessException("Restauração não confirmada.");
        if (confirmacaoTexto == null || !"RESTAURAR".equals(confirmacaoTexto.trim().toUpperCase())) {
            throw new BusinessException("Confirmação textual inválida. Informe RESTAURAR.");
        }
        BackupHistorico h = repo.findById(backupId).orElseThrow(() -> new BusinessException("Histórico de backup não encontrado."));
        restaurar(h.getCaminhoArquivo(), true);
    }

    @Transactional(readOnly=true)
    public List<BackupHistorico> listar() { return repo.findTop50ByOrderByCriadoEmDesc(); }

    @Transactional(readOnly=true)
    public BackupHistorico buscar(String id) { return repo.findById(id).orElseThrow(() -> new BusinessException("Backup não encontrado.")); }

    public Path resolverArquivoBackupSeguro(String caminhoOuNome) {
        if (caminhoOuNome == null || caminhoOuNome.isBlank()) throw new BusinessException("Arquivo de backup inválido.");
        String nome = Path.of(caminhoOuNome).getFileName().toString();
        if (!nome.equals(caminhoOuNome) && !Path.of(caminhoOuNome).isAbsolute()) {
            // bloqueia caminhos relativos com separadores
            throw new BusinessException("Caminho de backup inválido.");
        }
        if (nome.contains("..") || nome.contains("/") || nome.contains("\\")) throw new BusinessException("Caminho de backup inválido.");
        if (!nome.matches("[a-zA-Z0-9._-]+\\.sql")) throw new BusinessException("Nome de arquivo de backup inválido.");
        Path base = Path.of(getBackupDir()).toAbsolutePath().normalize();
        Path resolved = base.resolve(nome).normalize();
        if (!resolved.startsWith(base)) throw new BusinessException("Caminho de backup inválido.");
        // permite também caminho absoluto já salvo no histórico, desde que normalize para dentro do dir
        Path informado = Path.of(caminhoOuNome).toAbsolutePath().normalize();
        if (informado.startsWith(base) && informado.getFileName().toString().equals(nome)) return informado;
        return resolved;
    }

    @Transactional
    public int aplicarRetencao() {
        int manter = 20;
        List<BackupHistorico> todos = repo.findTop50ByOrderByCriadoEmDesc();
        if (todos.size() <= manter) return 0;
        return 0;
    }

    public boolean validarArquivo(String caminho) {
        try { return validarArquivo(Path.of(caminho)); } catch (Exception e) { return false; }
    }

    public boolean validarArquivo(Path p) {
        try {
            if (!Files.exists(p) || !Files.isRegularFile(p)) return false;
            if (Files.size(p) < 10) return false;
            try (BufferedReader br = Files.newBufferedReader(p)) {
                String first = br.readLine();
                if (first == null) return false;
                String head = first.toLowerCase();
                return head.contains("mysql") || head.contains("--") || head.contains("mariadb") || head.contains("dump");
            }
        } catch (Exception e) {
            return false;
        }
    }

    private String extrairDatabase(String url) {
        try {
            String s = url.substring(url.indexOf("//") + 2);
            s = s.substring(s.indexOf('/') + 1);
            int q = s.indexOf('?');
            if (q >= 0) s = s.substring(0, q);
            return s;
        } catch (Exception e) { return "gestao_financeira"; }
    }
    private String extrairHost(String url) {
        try { String s = url.substring(url.indexOf("//") + 2); s = s.substring(0, s.indexOf('/')); if (s.contains(":")) s = s.substring(0, s.indexOf(':')); return s; } catch (Exception e) { return "localhost"; }
    }
    private String extrairPort(String url) {
        try { String s = url.substring(url.indexOf("//") + 2); s = s.substring(0, s.indexOf('/')); if (s.contains(":")) return s.substring(s.indexOf(':') + 1); return "3306"; } catch (Exception e) { return "3306"; }
    }
    private String truncate(String s, int max){ if (s==null) return null; return s.length()<=max?s:s.substring(0,max); }
    private String esc(String s){ return s==null?"":s.replace("\\","\\\\").replace("\"","\\\""); }
}
