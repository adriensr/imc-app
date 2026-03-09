public class Pessoa {

    private String nome;
    private double altura;
    private double peso;
    private double imc;

    public Pessoa(String nome, double altura, double peso) {
        this.nome = nome;
        this.altura = altura;
        this.peso = peso;
        this.imc = calcularIMC();
    }

    private double calcularIMC() {
        if (altura <= 0) return 0;
        return peso / (altura * altura);
    }

    public String getClassificacaoIMC() {
        if (imc < 18.5)       return "Abaixo do Peso";
        else if (imc < 24.9)  return "Peso Normal";
        else if (imc < 29.9)  return "Sobrepeso";
        else if (imc < 34.9)  return "Obesidade Grau 1";
        else if (imc < 39.9)  return "Obesidade Grau 2";
        else                  return "Obesidade Grau 3";
    }

    // Getters
    public String getNome()    { return nome; }
    public double getAltura()  { return altura; }
    public double getPeso()    { return peso; }
    public double getImc()     { return imc; }

    // Para salvar em CSV
    public String toCSV() {
        return String.format("%s,%.2f,%.2f,%.2f", nome, altura, peso, imc)
                     .replace(',', ';'); // usa ; como separador para evitar conflito com decimais
    }

    // Para reconstruir a partir de uma linha CSV
    public static Pessoa fromCSV(String linha) {
        String[] partes = linha.split(";");
        if (partes.length < 3) throw new IllegalArgumentException("Linha inválida: " + linha);
        String nome   = partes[0].trim();
        double altura = Double.parseDouble(partes[1].trim().replace(',', '.'));
        double peso   = Double.parseDouble(partes[2].trim().replace(',', '.'));
        return new Pessoa(nome, altura, peso);
    }

    @Override
    public String toString() {
        return String.format("Pessoa{nome='%s', altura=%.2f, peso=%.2f, imc=%.2f (%s)}",
                nome, altura, peso, imc, getClassificacaoIMC());
    }
}
