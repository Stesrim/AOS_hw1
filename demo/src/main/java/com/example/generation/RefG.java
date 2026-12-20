package com.example.generation;

import java.util.List;
import java.util.Random;

import com.example.model.PageAccess;

public abstract class RefG{

    protected Random random;
    protected String name;

    public RefG(String name){
        this.random = new Random();
        this.name = name;
    }

    public String getName(){
        return this.name;
    }

    //使用一個執行的概念讓每一個生成方法的自定義(override)
    public abstract List<PageAccess> generate(int minPageNumber, int maxPageNumber, int length);
}

