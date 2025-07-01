package org.marshive.rpc;

import org.marshive.rpc.serializer.Serializer;
import org.marshive.rpc.spi.ExtensionLoaderManager;

import java.io.*;
import java.util.*;

public class SerializerTest {
    private static final int LOOP = 100;

    public static void main(String[] args) {
        testSimpleObject();
        testArray();
        testList();
        testSet();
        testMap();
        testComplexObject();
        testRpcReqResp();
        System.out.println("\n====================== 表格统计 ======================");
        printSummaryTable();
    }

    // 1. 简单对象
    private static void testSimpleObject() {
        runAllSerializers("简单对象", 42, Integer.class);
        runAllSerializers("字符串", "Hello, 世界！", String.class);
        runAllSerializers("POJO", new User("Tom", 18), User.class);
    }

    // 2. 数组（包装类）
    private static void testArray() {
        IntArrayWrapper arr = new IntArrayWrapper(new int[]{1, 2, 3, 4, 5});
        runAllSerializers("intArray", arr, IntArrayWrapper.class);
        StringArrayWrapper sarr = new StringArrayWrapper(new String[]{"a", "b", "c"});
        runAllSerializers("strArray", sarr, StringArrayWrapper.class);
        UserArrayWrapper uarr = new UserArrayWrapper(new User[]{new User("A", 1), new User("B", 2)});
        runAllSerializers("userArray", uarr, UserArrayWrapper.class);
    }

    // 3. List（包装类）
    private static void testList() {
        StringListWrapper list = new StringListWrapper(new ArrayList<>(Arrays.asList("x", "y", "z")));
        runAllSerializers("strList", list, StringListWrapper.class);
        UserListWrapper userList = new UserListWrapper(new ArrayList<>(Arrays.asList(new User("A", 1), new User("B", 2))));
        runAllSerializers("userList", userList, UserListWrapper.class);
    }

    // 4. Set（包装类）
    private static void testSet() {
        StringSetWrapper set = new StringSetWrapper(new HashSet<>(Arrays.asList("a", "b", "c")));
        runAllSerializers("strSet", set, StringSetWrapper.class);
        UserSetWrapper userSet = new UserSetWrapper(new HashSet<>(Arrays.asList(new User("A", 1), new User("B", 2))));
        runAllSerializers("userSet", userSet, UserSetWrapper.class);
    }

    // 5. Map（包装类）
    private static void testMap() {
        IntMapWrapper map = new IntMapWrapper(new HashMap<>());
        map.map.put("a", 1); map.map.put("b", 2);
        runAllSerializers("intMap", map, IntMapWrapper.class);
        UserMapWrapper userMap = new UserMapWrapper(new HashMap<>());
        userMap.map.put("u1", new User("Tom", 18));
        runAllSerializers("userMap", userMap, UserMapWrapper.class);
    }

    // 6. 复杂嵌套对象，包含ArrayList、HashMap、HashSet
    private static void testComplexObject() {
        ComplexObj obj = new ComplexObj();
        obj.name = "复杂";
        obj.nums = new int[]{1, 2, 3};
        obj.userList = new ArrayList<>(Arrays.asList(new User("A", 1), new User("B", 2)));
        obj.userMap = new HashMap<>();
        obj.userMap.put("x", new User("X", 10));
        obj.userSet = new HashSet<>(Arrays.asList(new User("A", 1), new User("B", 2)));
        runAllSerializers("complexObj", obj, ComplexObj.class);
    }

    // 7. RpcReq 和 RpcResp
    private static void testRpcReqResp() {
        // RpcReq - 多样化参数
        org.marshive.rpc.dto.RpcReq req = new org.marshive.rpc.dto.RpcReq();
        req.setReqId("req-001");
        req.setInterfaceName("org.marshive.api.UserService");
        req.setMethodName("getUser");
        req.setParams(new Object[]{"userA", 123, new User("Tom", 18), new int[]{1,2,3}});
        req.setParamTypes(new Class[]{String.class, int.class, User.class, int[].class});
        req.setGroup("Vip");
        req.setVersion("v2");
        runAllSerializers("RpcReq", req, org.marshive.rpc.dto.RpcReq.class);

        // RpcResp - success, data为字符串
        org.marshive.rpc.dto.RpcResp<String> resp1 = org.marshive.rpc.dto.RpcResp.success("req-001", "OK");
        runAllSerializers("RpcRespStr", resp1, org.marshive.rpc.dto.RpcResp.class);

        // RpcResp - success, data为User
        org.marshive.rpc.dto.RpcResp<User> resp2 = org.marshive.rpc.dto.RpcResp.success("req-002", new User("Alice", 20));
        runAllSerializers("RpcRespUser", resp2, org.marshive.rpc.dto.RpcResp.class);

        // RpcResp - success, data为List<User>
        ArrayList<User> userList = new ArrayList<>();
        userList.add(new User("A", 1));
        userList.add(new User("B", 2));
        org.marshive.rpc.dto.RpcResp<ArrayList<User>> resp3 = org.marshive.rpc.dto.RpcResp.success("req-003", userList);
        runAllSerializers("RpcRespUserList", resp3, org.marshive.rpc.dto.RpcResp.class);

        // RpcResp - fail
        org.marshive.rpc.dto.RpcResp<String> resp4 = org.marshive.rpc.dto.RpcResp.fail("req-004", "error msg");
        runAllSerializers("RpcRespFail", resp4, org.marshive.rpc.dto.RpcResp.class);
    }

    // 统计表格
    private static final StringBuilder summaryTable = new StringBuilder();
    private static final List<String[]> summaryRows = new ArrayList<>();

    private static <T> void runAllSerializers(String caseName, T obj, Class<? extends T> clazz) {
        // 先加Java
        addJavaSerializerResult(caseName, obj, clazz);
        // 再遍历SPI注册的序列化器
        Set<String> serializerNames = ExtensionLoaderManager.getLoader(Serializer.class).getAvailableExtensionNames();
        for (String name : serializerNames) {
            double totalRatio = 0, totalSer = 0, totalDeser = 0;
            int totalSize = 0;
            boolean supported = true;
            String errorMsg = null;
            for (int i = 0; i < LOOP; i++) {
                Serializer serializer = ExtensionLoaderManager.getLoader(Serializer.class).getInstance(name);
                try {
                    long startSer = System.nanoTime();
                    byte[] bytes = serializer.serialize(obj);
                    long endSer = System.nanoTime();
                    long serTime = endSer - startSer;

                    long startDeser = System.nanoTime();
                    T obj2 = serializer.deserialize(bytes, clazz);
                    long endDeser = System.nanoTime();
                    long deserTime = endDeser - startDeser;

                    totalRatio += 100.0 * bytes.length / getObjectSize(obj);
                    totalSer += serTime / 1_000_000.0;
                    totalDeser += deserTime / 1_000_000.0;
                    totalSize += bytes.length;

                    if (!isEquals(obj, obj2)) {
                        throw new AssertionError("[" + caseName + ", " + name + "] 反序列化后对象不等价\n原始: " + obj + "\n反序列化: " + obj2);
                    }
                } catch (Exception e) {
                    System.out.println("【警告】" + name + " 不支持用例 " + caseName + "，已跳过。原因: " + e.getMessage());
                    supported = false;
                    errorMsg = e.getClass().getSimpleName();
                    break;
                }
            }
            if (supported) {
                summaryRows.add(new String[]{
                        caseName, name,
                        String.format("%.2f", totalRatio / LOOP),
                        String.format("%.3f", totalSer / LOOP),
                        String.format("%.3f", totalDeser / LOOP),
                        String.valueOf(totalSize / LOOP)
                });
            } else {
                summaryRows.add(new String[]{
                        caseName, name, "N/A", "N/A", "N/A", errorMsg == null ? "N/A" : errorMsg
                });
            }
        }
    }

    // Java对比
    private static <T> void addJavaSerializerResult(String caseName, T obj, Class<? extends T> clazz) {
        double totalRatio = 0, totalSer = 0, totalDeser = 0;
        int totalSize = 0;
        for (int i = 0; i < LOOP; i++) {
            long startSer = System.nanoTime();
            byte[] bytes = javaSerialize(obj);
            long endSer = System.nanoTime();
            long serTime = endSer - startSer;

            long startDeser = System.nanoTime();
            T obj2 = javaDeserialize(bytes, clazz);
            long endDeser = System.nanoTime();
            long deserTime = endDeser - startDeser;

            totalRatio += 100.0 * bytes.length / getObjectSize(obj);
            totalSer += serTime / 1_000_000.0;
            totalDeser += deserTime / 1_000_000.0;
            totalSize += bytes.length;

            if (!isEquals(obj, obj2)) {
                throw new AssertionError("[" + caseName + ", Java] 反序列化后对象不等价\n原始: " + obj + "\n反序列化: " + obj2);
            }
        }
        summaryRows.add(new String[]{
                caseName, "Java",
                String.format("%.2f", totalRatio / LOOP),
                String.format("%.3f", totalSer / LOOP),
                String.format("%.3f", totalDeser / LOOP),
                String.valueOf(totalSize / LOOP)
        });
    }

    // Java实现
    private static byte[] javaSerialize(Object obj) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
            oos.flush();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    @SuppressWarnings("unchecked")
    private static <T> T javaDeserialize(byte[] bytes, Class<T> clazz) {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes);
             ObjectInputStream ois = new ObjectInputStream(bais)) {
            return (T) ois.readObject();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // 近似原始对象大小（用toString字节长度）
    private static int getObjectSize(Object obj) {
        return obj.toString().getBytes().length;
    }

    private static void printSummaryTable() {
        summaryTable.append("------------------------------------------------------------------------------------------\n");
        summaryTable.append(String.format("%-14s %-16s %-16s %-18s %-18s %-12s\n",
                "Case", "Serializer", "Ratio(%)", "SerTime(ms)", "DeserTime(ms)", "Bytes"));
        summaryTable.append("------------------------------------------------------------------------------------------\n");
        String lastCase = null;
        for (String[] row : summaryRows) {
            if (lastCase != null && !lastCase.equals(row[0])) {
                summaryTable.append("------------------------------------------------------------------------------------------\n");
                summaryTable.append(String.format("%-14s %-16s %-16s %-18s %-18s %-12s\n",
                        "Case", "Serializer", "Ratio(%)", "SerTime(ms)", "DeserTime(ms)", "Bytes"));
                summaryTable.append("------------------------------------------------------------------------------------------\n");
            }
            summaryTable.append(String.format("%-14s %-16s %-16s %-18s %-18s %-12s\n",
                    row[0], row[1], row[2], row[3], row[4], row[5]));
            lastCase = row[0];
        }
        System.out.print(summaryTable);
    }

    // 示例POJO
    static class User implements Serializable {
        String name;
        int age;
        public User() {}
        public User(String name, int age) { this.name = name; this.age = age; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            User user = (User) o;
            return age == user.age && Objects.equals(name, user.name);
        }
        @Override public int hashCode() { return Objects.hash(name, age); }
        @Override public String toString() { return "User{" + name + "," + age + "}"; }
    }

    // 包装类定义
    static class IntArrayWrapper implements Serializable {
        public int[] arr;
        public IntArrayWrapper() {}
        public IntArrayWrapper(int[] arr) { this.arr = arr; }
        @Override public boolean equals(Object o) { return o instanceof IntArrayWrapper && Arrays.equals(arr, ((IntArrayWrapper) o).arr); }
        @Override public int hashCode() { return Arrays.hashCode(arr); }
        @Override public String toString() { return Arrays.toString(arr); }
    }
    static class StringArrayWrapper implements Serializable {
        public String[] arr;
        public StringArrayWrapper() {}
        public StringArrayWrapper(String[] arr) { this.arr = arr; }
        @Override public boolean equals(Object o) { return o instanceof StringArrayWrapper && Arrays.equals(arr, ((StringArrayWrapper) o).arr); }
        @Override public int hashCode() { return Arrays.hashCode(arr); }
        @Override public String toString() { return Arrays.toString(arr); }
    }
    static class UserArrayWrapper implements Serializable {
        public User[] arr;
        public UserArrayWrapper() {}
        public UserArrayWrapper(User[] arr) { this.arr = arr; }
        @Override public boolean equals(Object o) { return o instanceof UserArrayWrapper && Arrays.deepEquals(arr, ((UserArrayWrapper) o).arr); }
        @Override public int hashCode() { return Arrays.deepHashCode(arr); }
        @Override public String toString() { return Arrays.toString(arr); }
    }
    static class StringListWrapper implements Serializable {
        public ArrayList<String> list;
        public StringListWrapper() {}
        public StringListWrapper(ArrayList<String> list) { this.list = list; }
        @Override public boolean equals(Object o) { return o instanceof StringListWrapper && Objects.equals(list, ((StringListWrapper) o).list); }
        @Override public int hashCode() { return Objects.hash(list); }
        @Override public String toString() { return String.valueOf(list); }
    }
    static class UserListWrapper implements Serializable {
        public ArrayList<User> list;
        public UserListWrapper() {}
        public UserListWrapper(ArrayList<User> list) { this.list = list; }
        @Override public boolean equals(Object o) { return o instanceof UserListWrapper && Objects.equals(list, ((UserListWrapper) o).list); }
        @Override public int hashCode() { return Objects.hash(list); }
        @Override public String toString() { return String.valueOf(list); }
    }
    static class StringSetWrapper implements Serializable {
        public HashSet<String> set;
        public StringSetWrapper() {}
        public StringSetWrapper(HashSet<String> set) { this.set = set; }
        @Override public boolean equals(Object o) { return o instanceof StringSetWrapper && Objects.equals(set, ((StringSetWrapper) o).set); }
        @Override public int hashCode() { return Objects.hash(set); }
        @Override public String toString() { return String.valueOf(set); }
    }
    static class UserSetWrapper implements Serializable {
        public HashSet<User> set;
        public UserSetWrapper() {}
        public UserSetWrapper(HashSet<User> set) { this.set = set; }
        @Override public boolean equals(Object o) { return o instanceof UserSetWrapper && Objects.equals(set, ((UserSetWrapper) o).set); }
        @Override public int hashCode() { return Objects.hash(set); }
        @Override public String toString() { return String.valueOf(set); }
    }
    static class IntMapWrapper implements Serializable {
        public HashMap<String, Integer> map;
        public IntMapWrapper() { map = new HashMap<>(); }
        public IntMapWrapper(HashMap<String, Integer> map) { this.map = map; }
        @Override public boolean equals(Object o) { return o instanceof IntMapWrapper && Objects.equals(map, ((IntMapWrapper) o).map); }
        @Override public int hashCode() { return Objects.hash(map); }
        @Override public String toString() { return String.valueOf(map); }
    }
    static class UserMapWrapper implements Serializable {
        public HashMap<String, User> map;
        public UserMapWrapper() { map = new HashMap<>(); }
        public UserMapWrapper(HashMap<String, User> map) { this.map = map; }
        @Override public boolean equals(Object o) { return o instanceof UserMapWrapper && Objects.equals(map, ((UserMapWrapper) o).map); }
        @Override public int hashCode() { return Objects.hash(map); }
        @Override public String toString() { return String.valueOf(map); }
    }

    // 复杂嵌套对象
    static class ComplexObj implements Serializable {
        String name;
        int[] nums;
        ArrayList<User> userList;
        HashMap<String, User> userMap;
        HashSet<User> userSet;
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ComplexObj that = (ComplexObj) o;
            return Objects.equals(name, that.name)
                    && Arrays.equals(nums, that.nums)
                    && Objects.equals(userList, that.userList)
                    && Objects.equals(userMap, that.userMap)
                    && Objects.equals(userSet, that.userSet);
        }
        @Override public int hashCode() {
            int result = Objects.hash(name, userList, userMap, userSet);
            result = 31 * result + Arrays.hashCode(nums);
            return result;
        }
        @Override public String toString() {
            return "ComplexObj{" + name + ", nums=" + Arrays.toString(nums) + ", userList=" + userList + ", userMap=" + userMap + ", userSet=" + userSet + "}";
        }
    }

    // 内容相等判断，兼容所有数组、集合和对象类型
    private static boolean isEquals(Object a, Object b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        Class<?> clazz = a.getClass();
        if (!clazz.equals(b.getClass())) {
            // 允许 List/Map 等不同实现但内容一致
            if (a instanceof List && b instanceof List) {
                return listEquals((List<?>) a, (List<?>) b);
            }
            if (a instanceof Map && b instanceof Map) {
                return ((Map<?, ?>) a).equals((Map<?, ?>) b);
            }
            // 其他类型严格类型一致
            return false;
        }
        if (clazz.isArray()) {
            if (clazz == int[].class) return Arrays.equals((int[]) a, (int[]) b);
            if (clazz == long[].class) return Arrays.equals((long[]) a, (long[]) b);
            if (clazz == byte[].class) return Arrays.equals((byte[]) a, (byte[]) b);
            if (clazz == short[].class) return Arrays.equals((short[]) a, (short[]) b);
            if (clazz == char[].class) return Arrays.equals((char[]) a, (char[]) b);
            if (clazz == float[].class) return Arrays.equals((float[]) a, (float[]) b);
            if (clazz == double[].class) return Arrays.equals((double[]) a, (double[]) b);
            if (clazz == boolean[].class) return Arrays.equals((boolean[]) a, (boolean[]) b);
            // 对象数组
            return Arrays.deepEquals((Object[]) a, (Object[]) b);
        }
        if (a instanceof List && b instanceof List) {
            return listEquals((List<?>) a, (List<?>) b);
        }
        if (a instanceof Map && b instanceof Map) {
            return ((Map<?, ?>) a).equals((Map<?, ?>) b);
        }
        return Objects.equals(a, b);
    }

    private static boolean listEquals(List<?> a, List<?> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            if (!isEquals(a.get(i), b.get(i))) return false;
        }
        return true;
    }
} 