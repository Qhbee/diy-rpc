package org.marshive.rpc;

import lombok.extern.slf4j.Slf4j;
import org.marshive.rpc.compressor.Compressor;
import org.marshive.rpc.spi.ExtensionLoaderManager;

import java.util.Arrays;
import java.util.Random;
import java.util.Set;

@Slf4j
public class CompressorTest {

    public static void main(String[] args) {
        testShortArray();
        testLongArray();
        testAllSame();
        testAllDifferent();
        testRandomArray();
        testPartiallyRepeated();
        System.out.println("所有压缩器所有用例测试通过！");
        System.out.println("\n====================== 表格统计 ======================");
        printSummaryTable();
    }

    // 表格统计相关
    private static final int LOOP = 100;
    private static final String[] CASES = {"较短数组", "较长数组", "完全重复", "完全不同", "完全随机", "部分重复"};
    private static final byte[][] CASE_DATA = {
            createShortArray(),
            createLongArray(),
            createAllSame(),
            createAllDifferent(),
            createRandomArray(),
            createPartiallyRepeated()
    };
    private static final StringBuilder summaryTable = new StringBuilder();

    // 各类数据生成
    private static byte[] createShortArray() {
        return new byte[]{1, 2, 3, 4, 5};
    }

    private static byte[] createLongArray() {
        byte[] data = new byte[1000];
        for (int i = 0; i < data.length; i++) data[i] = (byte) (i % 128);
        return data;
    }

    private static byte[] createAllSame() {
        byte[] data = new byte[50];
        Arrays.fill(data, (byte) 7);
        return data;
    }

    private static byte[] createAllDifferent() {
        byte[] data = new byte[50];
        for (int i = 0; i < data.length; i++) data[i] = (byte) i;
        return data;
    }

    private static byte[] createRandomArray() {
        byte[] data = new byte[50];
        Random r = new Random(42);
        r.nextBytes(data);
        return data;
    }

    private static byte[] createPartiallyRepeated() {
        byte[] data = new byte[30];
        for (int i = 0; i < 10; i++) data[i] = 1;
        for (int i = 10; i < 20; i++) data[i] = (byte) (i - 10);
        for (int i = 20; i < 30; i++) data[i] = 1;
        return data;
    }

    // 较短数组
    private static void testShortArray() {
        byte[] data = {1, 2, 3, 4, 5};
        runAllCompressors("较短数组", data);
    }

    // 较长数组
    private static void testLongArray() {
        byte[] data = createLongArray();
        runAllCompressors("较长数组", data);
    }

    // 完全重复
    private static void testAllSame() {
        byte[] data = createAllSame();
        runAllCompressors("完全重复", data);
    }

    // 完全不同
    private static void testAllDifferent() {
        byte[] data = createAllDifferent();
        runAllCompressors("完全不同", data);
    }

    // 完全随机
    private static void testRandomArray() {
        byte[] data = createRandomArray();
        runAllCompressors("完全随机", data);
    }

    // 部分重复
    private static void testPartiallyRepeated() {
        byte[] data = createPartiallyRepeated();
        runAllCompressors("部分重复", data);
    }

    private static void runAllCompressors(String caseName, byte[] original) {
        Set<String> compressorNames = ExtensionLoaderManager.getLoader(Compressor.class).getAvailableExtensionNames();
        for (String name : compressorNames) {
            Compressor compressor = ExtensionLoaderManager.getLoader(Compressor.class).getInstance(name);
            long startCompress = System.nanoTime();
            byte[] compressed = compressor.compress(original);
            long endCompress = System.nanoTime();
            long compressTime = endCompress - startCompress;

            long startDecompress = System.nanoTime();
            byte[] decompressed = compressor.decompress(compressed);
            long endDecompress = System.nanoTime();
            long decompressTime = endDecompress - startDecompress;

            System.out.println("【" + caseName + ", " + name + "] 原始: " + bytesToString(original));
            System.out.println("【" + caseName + ", " + name + "] 压缩: " + bytesToString(compressed));
            System.out.println("【" + caseName + ", " + name + "] 解压: " + bytesToString(decompressed));
            System.out.println("【" + caseName + ", " + name + "] 压缩率: " + (100.0 * compressed.length / original.length) + "%");
            System.out.println("【" + caseName + ", " + name + "] 压缩耗时: " + compressTime / 1_000_000.0 + " ms");
            System.out.println("【" + caseName + ", " + name + "] 解压耗时: " + decompressTime / 1_000_000.0 + " ms");
            assertArrayEquals(original, decompressed, caseName + ", " + name);
        }
        System.out.println("该用例所有压缩器测试通过！");
    }

    private static void assertArrayEquals(byte[] expected, byte[] actual, String name) {
        if (expected == actual) return;
        if (expected == null || actual == null || expected.length != actual.length) {
            throw new AssertionError("[" + name + "] 数组长度不一致，期望: " + (expected == null ? "null" : expected.length) + ", 实际: " + (actual == null ? "null" : actual.length));
        }
        for (int i = 0; i < expected.length; i++) {
            if (expected[i] != actual[i]) {
                throw new AssertionError("[" + name + "] 数组内容不一致，第" + i + "个元素期望: " + expected[i] + ", 实际: " + actual[i]);
            }
        }
    }

    private static String bytesToString(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < bytes.length; i++) {
            sb.append(bytes[i]);
            if (i < bytes.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private static void printSummaryTable() {
        Set<String> compressorNames = ExtensionLoaderManager.getLoader(Compressor.class).getAvailableExtensionNames();
        // 表头
        summaryTable.append("-----------------------------------------------------------\n");
        int caseIdx = 0;
        for (String caseName : CASES) {
            summaryTable.append(String.format("%-9s %-8s %-8s %-10s %-10s\n", " 用例 ", "压缩器", "压缩率(%)", "压缩耗时(ms)", "解压耗时(ms)"));
            summaryTable.append("-----------------------------------------------------------\n");
            byte[] original = CASE_DATA[caseIdx++];
            for (String name : compressorNames) {
                double totalRatio = 0, totalCompress = 0, totalDecompress = 0;
                for (int i = 0; i < LOOP; i++) {
                    Compressor compressor = ExtensionLoaderManager.getLoader(Compressor.class).getInstance(name);
                    long startCompress = System.nanoTime();
                    byte[] compressed = compressor.compress(original);
                    long endCompress = System.nanoTime();
                    long compressTime = endCompress - startCompress;

                    long startDecompress = System.nanoTime();
                    byte[] decompressed = compressor.decompress(compressed);
                    long endDecompress = System.nanoTime();
                    long decompressTime = endDecompress - startDecompress;

                    totalRatio += 100.0 * compressed.length / original.length;
                    totalCompress += compressTime / 1_000_000.0;
                    totalDecompress += decompressTime / 1_000_000.0;
                    assertArrayEquals(original, decompressed, caseName + ", " + name);
                }
                summaryTable.append(String.format("%-8s %-10s %-10.2f %-12.3f %-12.3f\n",
                        caseName, name,
                        totalRatio / LOOP,
                        totalCompress / LOOP,
                        totalDecompress / LOOP));
            }
            summaryTable.append("-----------------------------------------------------------\n");
        }
        System.out.print(summaryTable);
    }
}