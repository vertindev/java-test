public class TesteCodigoRefatorado {
    public static void main(String[] args) {
        System.out.println("=== TESTE DO CÓDIGO REFATORADO ===");
        
        // Teste com valores válidos
        System.out.println("\n1. Teste com valores válidos:");
        try {
            double imc = CalculoIMC.calcularPeso(70.0, 1.75);
            String classificacao = CalculoIMC.classificarIMC(imc);
            System.out.println("   Peso: 70kg, Altura: 1.75m");
            System.out.println("   IMC: " + String.format("%.2f", imc) + " kg/m²");
            System.out.println("   Classificação: " + classificacao);
        } catch (Exception e) {
            System.out.println("   ERRO: " + e.getMessage());
        }
        
        // Teste com valores inválidos
        System.out.println("\n2. Teste com valores inválidos:");
        try {
            double imc = CalculoIMC.calcularPeso(-10.0, 1.70);
            System.out.println("   ERRO: Deveria ter lançado exceção!");
        } catch (IllegalArgumentException e) {
            System.out.println("   ✓ Exceção capturada: " + e.getMessage());
        }
        
        try {
            double imc = CalculoIMC.calcularPeso(70.0, 0.0);
            System.out.println("   ERRO: Deveria ter lançado exceção!");
        } catch (IllegalArgumentException e) {
            System.out.println("   ✓ Exceção capturada: " + e.getMessage());
        }
        
        try {
            double imc = CalculoIMC.calcularPeso(600.0, 1.70);
            System.out.println("   ERRO: Deveria ter lançado exceção!");
        } catch (IllegalArgumentException e) {
            System.out.println("   ✓ Exceção capturada: " + e.getMessage());
        }
        
        try {
            double imc = CalculoIMC.calcularPeso(70.0, 4.0);
            System.out.println("   ERRO: Deveria ter lançado exceção!");
        } catch (IllegalArgumentException e) {
            System.out.println("   ✓ Exceção capturada: " + e.getMessage());
        }
        
        // Teste de classificação
        System.out.println("\n3. Teste de classificação:");
        System.out.println("   IMC 15.0: " + CalculoIMC.classificarIMC(15.0));
        System.out.println("   IMC 22.0: " + CalculoIMC.classificarIMC(22.0));
        System.out.println("   IMC 30.0: " + CalculoIMC.classificarIMC(30.0));
        System.out.println("   IMC 45.0: " + CalculoIMC.classificarIMC(45.0));
        
        System.out.println("\n=== TESTE CONCLUÍDO ===");
    }
}
