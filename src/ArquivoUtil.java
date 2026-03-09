import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class ArquivoUtil {

    private static final String NOME_ARQUIVO = "dados_pessoas.txt";

    /**
     * Salva a lista de pessoas no arquivo CSV.
     * Cada linha contém: nome;altura;peso;imc
     */
    public static void salvar(List<Pessoa> pessoas) throws IOException {
        try (FileWriter fw = new FileWriter(NOME_ARQUIVO, false);
             BufferedWriter bw = new BufferedWriter(fw)) {

            // Cabeçalho
            bw.write("nome;altura;peso;imc");
            bw.newLine();

            for (Pessoa p : pessoas) {
                bw.write(p.toCSV());
                bw.newLine();
            }
        }
    }

    /**
     * Carrega as pessoas do arquivo CSV e retorna a lista.
     */
    public static List<Pessoa> carregar() throws IOException {
        List<Pessoa> pessoas = new ArrayList<>();
        File arquivo = new File(NOME_ARQUIVO);

        if (!arquivo.exists()) {
            return pessoas; // retorna lista vazia se o arquivo não existir
        }

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            boolean primeiraLinha = true;

            while ((linha = br.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;

                // Pular cabeçalho
                if (primeiraLinha) {
                    primeiraLinha = false;
                    if (linha.startsWith("nome")) continue;
                }

                try {
                    Pessoa p = Pessoa.fromCSV(linha);
                    pessoas.add(p);
                } catch (Exception e) {
                    System.err.println("Erro ao ler linha: " + linha + " — " + e.getMessage());
                }
            }
        }

        return pessoas;
    }

    public static String getNomeArquivo() {
        return NOME_ARQUIVO;
    }
}
