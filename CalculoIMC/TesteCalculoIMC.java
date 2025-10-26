import java.io.*;
import java.util.Scanner;

public class TesteCalculoIMC {
    public static void main(String[] args) {
        System.out.println("=== TESTE EXPLORATÓRIO DO CALCULO IMC ===\n");
        
        // Teste 1: Valores normais
        System.out.println("TESTE 1: Valores normais (70kg, 1.75m)");
        testarIMC(70.0, 1.75);
        
        // Teste 2: Valores extremos - peso muito alto
        System.out.println("\nTESTE 2: Peso muito alto (200kg, 1.80m)");
        testarIMC(200.0, 1.80);
        
        // Teste 3: Valores extremos - altura muito baixa
        System.out.println("\nTESTE 3: Altura muito baixa (60kg, 0.5m)");
        testarIMC(60.0, 0.5);
        
        // Teste 4: Valores limítrofes - peso zero
        System.out.println("\nTESTE 4: Peso zero (0kg, 1.70m)");
        testarIMC(0.0, 1.70);
        
        // Teste 5: Valores limítrofes - altura zero
        System.out.println("\nTESTE 5: Altura zero (70kg, 0m)");
        testarIMC(70.0, 0.0);
        
        // Teste 6: Valores negativos
        System.out.println("\nTESTE 6: Peso negativo (-10kg, 1.70m)");
        testarIMC(-10.0, 1.70);
        
        // Teste 7: Valores negativos
        System.out.println("\nTESTE 7: Altura negativa (70kg, -1.70m)");
        testarIMC(70.0, -1.70);
        
        // Teste 8: Valores muito altos
        System.out.println("\nTESTE 8: Valores muito altos (500kg, 3.5m)");
        testarIMC(500.0, 3.5);
    }
    
    public static void testarIMC(double peso, double altura) {
        try {
            double imc = CalculoIMC.calcularPeso(peso, altura);
            String classificacao = CalculoIMC.classificarIMC(imc);
            
            System.out.printf("Peso: %.2f kg, Altura: %.2f m\n", peso, altura);
            System.out.printf("IMC: %.2f kg/m²\n", imc);
            System.out.printf("Classificação: %s\n", classificacao);
            
            // Verificar se há problemas
            if (peso <= 0 || altura <= 0) {
                System.out.println("⚠️  PROBLEMA: Valores inválidos (zero ou negativos)");
            }
            if (imc < 0) {
                System.out.println("⚠️  PROBLEMA: IMC negativo!");
            }
            if (Double.isInfinite(imc) || Double.isNaN(imc)) {
                System.out.println("⚠️  PROBLEMA: IMC infinito ou NaN!");
            }
            
        } catch (Exception e) {
            System.out.println("❌ ERRO: " + e.getMessage());
        }
    }
}
