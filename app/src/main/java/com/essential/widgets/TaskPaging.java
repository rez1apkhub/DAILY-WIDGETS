package com.essential.widgets;
/** Responsive page capacity, keeping a navigation row only when needed. */
final class TaskPaging {
    static int capacity(int height,int total,boolean note){
        int available=height-50-(note?30:0);
        int count=Math.max(1,Math.min(6,available/29));
        if(total>count)count=Math.max(1,Math.min(6,(available-22)/29));
        return count;
    }
    static int pages(int total,int capacity){return Math.max(1,(total+capacity-1)/capacity);}
    static int clamp(int page,int pages){return Math.max(0,Math.min(Math.max(0,pages-1),page));}
    private TaskPaging(){}
}
