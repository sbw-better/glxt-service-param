package com.citics.glxt;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Test {
    public static void main(String[] args) {
        System.out.println("欢迎来到编程导航的 Spring AI 教程！");

        // 显示一些基本的系统信息
        System.out.println("Java 版本：" + System.getProperty("java.version"));
        System.out.println("Java 安装路径：" + System.getProperty("java.home"));
        System.out.println("系统变量：" + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        System.out.println("111111" + System.getProperties());
        System.out.println("222222" + System.getenv());


        // 创建术语及其解释的映射
        Map<String, String> terminology = new HashMap<>();
        terminology.put("llm", "大型语言模型 (Large Language Model) - 一种经过训练可以理解和生成自然语言的AI模型。");
        terminology.put("prompt", "提示词 - 给AI模型的输入文本，用于指导模型生成特定类型的输出。");
        terminology.put("embedding", "嵌入 - 将文本、图像等数据转换为数值向量的过程，使AI系统能够处理这些数据。");
        terminology.put("token", "标记 - LLM处理文本的基本单位，可能是一个单词、单词的一部分或标点符号。");
        terminology.put("rag", "检索增强生成 (Retrieval-Augmented Generation) - 结合检索系统和生成模型的技术，提高生成内容的准确性。");

        Scanner scanner = new Scanner(System.in);

        System.out.println("欢迎使用编程导航 AI 术语解释器！");
        System.out.println("请输入你想了解的 AI 术语 (llm, prompt, embedding, token, rag)，或输入 'exit' 退出:");

        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().toLowerCase().trim();

            if (input.equals("exit")) {
                System.out.println("谢谢使用！");
                break;
            }

            if (terminology.containsKey(input)) {
                System.out.println(terminology.get(input));
            } else {
                System.out.println("抱歉，找不到该术语的解释。请尝试其他术语或检查拼写。");
            }
        }

        scanner.close();

    }
}
