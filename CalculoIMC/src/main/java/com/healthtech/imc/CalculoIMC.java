package com.healthtech.imc;

import java.util.Scanner;

/**
 * Classe para cálculo do Índice de Massa Corporal (IMC)
 * Versão melhorada com validações e tratamento de erros
 */
public class CalculoIMC {
    
    // Constantes para validação
    private static final double PESO_MINIMO = 0.1;
    private static final double PESO_MAXIMO = 500.0;
    private static final double ALTURA_MINIMA = 0.5;
    private static final double ALTURA_MAXIMA = 3.0;
    
    /**
     * Classifica o IMC de acordo com os padrões da OMS
     * @param imc valor do IMC calculado
     * @return classificação do IMC
     */
    public static String classificarIMC(double imc) {
        if (imc < 16.0) {
            return "Magreza grave";
        }
        else if (imc >= 16.0 && imc < 17.0) {
            return "Magreza moderada";
        }
        else if (imc >= 17.0 && imc < 18.5) {
            return "Magreza leve";
        }
        else if (imc >= 18.5 && imc < 25.0) {
            return "Saudável";
        }
        else if (imc >= 25.0 && imc < 30.0) {
            return "Sobrepeso";
        }
        else if (imc >= 30.0 && imc < 35.0) {
            return "Obesidade Grau I";
        }
        else if (imc >= 35.0 && imc < 40.0) {
            return "Obesidade Grau II";
        }
        else {
            return "Obesidade Grau III";
        }
    }
    
    /**
     * Calcula o IMC a partir do peso e altura
     * @param peso peso em quilogramas
     * @param altura altura em metros
     * @return valor do IMC
     * @throws IllegalArgumentException se os valores forem inválidos
     */
    public static double calcularIMC(double peso, double altura) {
        if (peso <= 0) {
            throw new IllegalArgumentException("Peso deve ser maior que zero");
        }
        if (altura <= 0) {
            throw new IllegalArgumentException("Altura deve ser maior que zero");
        }
        if (peso > PESO_MAXIMO) {
            throw new IllegalArgumentException("Peso muito alto (máximo: " + PESO_MAXIMO + " kg)");
        }
        if (altura > ALTURA_MAXIMA) {
            throw new IllegalArgumentException("Altura muito alta (máximo: " + ALTURA_MAXIMA + " m)");
        }
        
        return peso / (altura * altura);
    }
    
    /**
     * Valida se os valores de entrada são aceitáveis
     * @param peso peso em quilogramas
     * @param altura altura em metros
     * @return true se os valores são válidos
     */
    public static boolean validarEntrada(double peso, double altura) {
        return peso >= PESO_MINIMO && peso <= PESO_MAXIMO &&
               altura >= ALTURA_MINIMA && altura <= ALTURA_MAXIMA;
    }
    
    /**
     * Verifica se os valores são extremos mas válidos
     * @param peso peso em quilogramas
     * @param altura altura em metros
     * @return mensagem de aviso se os valores são extremos
     */
    public static String verificarValoresExtremos(double peso, double altura) {
        StringBuilder avisos = new StringBuilder();
        
        if (peso > 200) {
            avisos.append("Aviso: Peso muito alto. Confirme se está correto.\n");
        }
        if (altura > 2.5) {
            avisos.append("Aviso: Altura muito alta. Confirme se está correto.\n");
        }
        if (peso < 30) {
            avisos.append("Aviso: Peso muito baixo. Confirme se está correto.\n");
        }
        if (altura < 1.0) {
            avisos.append("Aviso: Altura muito baixa. Confirme se está correto.\n");
        }
        
        return avisos.toString();
    }
    
    /**
     * Método principal do programa
     * @param versao versão do programa
     */
    public static void programaIMC(String versao) {
        double peso, altura, imc;
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("===========================");
        System.out.printf("Cálculo do IMC - Versão %s\n", versao);
        System.out.println("===========================");
        
        try {
            System.out.print("Insira o seu peso em quilogramas: ");
            peso = Double.parseDouble(scanner.nextLine());
            
            System.out.print("Insira a sua altura em metros: ");
            altura = Double.parseDouble(scanner.nextLine());
            
            // Verificar valores extremos
            String avisos = verificarValoresExtremos(peso, altura);
            if (!avisos.isEmpty()) {
                System.out.println("\n" + avisos);
            }
            
            // Calcular IMC
            imc = calcularIMC(peso, altura);
            
            System.out.printf("\nSeu índice de massa corporal é: %.2f kg/m²\n", imc);
            System.out.printf("Classificação: %s.\n", classificarIMC(imc));
            
        } catch (NumberFormatException e) {
            System.out.println("Erro: Valor inválido. Insira apenas números.");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro inesperado: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
    
    /**
     * Método principal
     * @param args argumentos da linha de comando
     */
    public static void main(String[] args) {
        String versao = "2.0";
        programaIMC(versao);
    }
}
