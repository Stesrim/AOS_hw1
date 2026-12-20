package com.example;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


import com.example.algorithm.*;
import com.example.data.Data;
import com.example.generation.CustomG;
import com.example.generation.LocalityG;
import com.example.generation.RandomG;
import com.example.generation.RefG;
import com.example.model.PageAccess;

public class Main{
    public static void main(String[] args){
        int[] frameSizes = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
        int Length = 150000;
        int minPage = 1;
        int maxPage = 1500;
        List<RefG> generators = List.of(
            new RandomG("Random"), 
            new LocalityG("Locality"),
            new CustomG("Custom")
        );

        // build different types of algorithm
        List<Algorithm> algorithms = List.of(
            new FIFO("FIFO"),
            new MFU("MFU"),
            new ESC("ESC"),
            new Custom("Custom")
        );
        List<ResultRecord> allResults = new ArrayList<>();
        for(RefG generator : generators){
            System.out.println("Reference String Generator: " + generator.getName());
            // 針對每一種 Frame 大小進行測試
            List<PageAccess> pageAccesses = generator.generate(minPage, maxPage, Length);
            for(int frameSize : frameSizes){
                System.out.println("\nMemory Frame Size = " + frameSize );
                System.out.printf("%-25s | %-12s | %-12s | %-12s%n", 
                                  "Algorithm Name", "Page Faults", "Disk Writes", "Interrupts");
                System.out.println("-------------------------------------------------------------------------");
                //跑演算法
                for(Algorithm algo : algorithms){
                    //重置演算法內部狀態與 Frame 大小
                    algo.reset(frameSize);
                    //執行模擬
                    Data result = algo.execute(pageAccesses);
                    //印出數據成果
                    System.out.printf("%-25s | %-12d | %-12d | %-12d%n",
                            algo.getName(),
                            result.getPageFaults(),
                            result.getDiskWrites(),
                            result.getInterrupts());
                    allResults.add(new ResultRecord(generator.getName(), frameSize, algo.getName(), result.getPageFaults(), result.getDiskWrites(), result.getInterrupts()));
                }
            }
            System.out.println("\n");
        }
        //把結果存入CSV&TXT
        exportToCSV(allResults, "output/results.csv");
        exportToTxt(allResults, "output/results_summary.txt");
    }
    private static void exportToCSV(List<ResultRecord> records, String filePath){
        File file = new File(filePath);
        //如果不存在就放一個新的進去
        if(file.getParentFile() != null){
            file.getParentFile().mkdirs();
        }
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(file))){
            writer.write("WorkloadGenerator,FrameSize,Algorithm,PageFaults,DiskWrites,Interrupts\n");
            for(ResultRecord r : records){
                writer.write(String.format("%s,%d,%s,%d,%d,%d\n", r.generatorName, r.frameSize, r.algorithmName, r.pageFaults, r.diskWrites, r.interrupts));
            }
            System.out.println("匯出成功(CSV): " + file.getAbsolutePath());
        }catch (IOException e){
            System.err.println("匯出失敗(CSV): " + e.getMessage());
        }
    }

    //匯出TXT
    private static void exportToTxt(List<ResultRecord> records, String filePath){
        File file = new File(filePath);
        if(file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try(BufferedWriter writer = new BufferedWriter(new FileWriter(file))){
            writer.write("Advanced OS Homework: Page Replacement Simulation Results\n");
            String currentGen = "";
            int currentFrame = -1;
            for(ResultRecord r : records){
                if(!r.generatorName.equals(currentGen)){
                    currentGen = r.generatorName;
                    writer.write("Generator: " + currentGen + "\n");
                }

                if(r.frameSize != currentFrame){
                    currentFrame = r.frameSize;
                    writer.write(String.format("\nMemory Frame Size = %d\n", currentFrame));
                    writer.write(String.format("%-25s | %-12s | %-12s | %-12s\n", "Algorithm Name", "Page Faults", "Disk Writes", "Interrupts"));
                    writer.write("-------------------------------------------------------------------------\n");
                }

                writer.write(String.format("%-25s | %-12d | %-12d | %-12d\n", r.algorithmName, r.pageFaults, r.diskWrites, r.interrupts));
            }
            System.out.println("匯出成功(TXT): " + file.getAbsolutePath());
        }catch (IOException e){
            System.err.println("匯出失敗(TXT): " + e.getMessage());
        }
    }
    //把數據用這個形式包起來
    static class ResultRecord{
        String generatorName;
        int frameSize;
        String algorithmName;
        int pageFaults;
        int diskWrites;
        int interrupts;

        ResultRecord(String generatorName, int frameSize, String algorithmName, int pageFaults, int diskWrites, int interrupts){
            this.generatorName = generatorName;
            this.frameSize = frameSize;
            this.algorithmName = algorithmName;
            this.pageFaults = pageFaults;
            this.diskWrites = diskWrites;
            this.interrupts = interrupts;
        }
    }
}
//
//早く卒業したいなあああ~(つ﹏⊂)