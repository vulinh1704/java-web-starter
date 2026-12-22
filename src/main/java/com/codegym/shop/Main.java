package com.codegym.shop;

import com.codegym.shop.server.WebServer;

/** Điểm bắt đầu của ứng dụng. Bấm Run ở đây để bật máy chủ web. */
public class Main {

    public static void main(String[] args) throws Exception {
        new WebServer(8080, "/shop").start();
    }
}
