import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public final class MatrixTest {
    private static Matrix matrix(String[][] v) {
        BigDecimal[][] a = new BigDecimal[v.length][v[0].length];
        for (int i=0;i<v.length;i++) for (int j=0;j<v[0].length;j++) a[i][j]=new BigDecimal(v[i][j]);
        return new Matrix(a);
    }
    private static void equal(BigDecimal actual, String expected) {
        if (actual.compareTo(new BigDecimal(expected)) != 0) throw new AssertionError("Ожидалось " + expected + ", получено " + actual);
    }
    private static BigInteger reference(int[][] a) {
        if (a.length==1) return BigInteger.valueOf(a[0][0]);
        BigInteger sum=BigInteger.ZERO;
        for (int j=0;j<a.length;j++) {
            int[][] minor=new int[a.length-1][a.length-1];
            for (int r=1;r<a.length;r++) { int p=0; for(int c=0;c<a.length;c++) if(c!=j) minor[r-1][p++]=a[r][c]; }
            BigInteger term=BigInteger.valueOf(a[0][j]).multiply(reference(minor));
            sum=j%2==0?sum.add(term):sum.subtract(term);
        }
        return sum;
    }
    public static void main(String[] args) throws Exception {
        Matrix a=matrix(new String[][]{{"1","2"},{"3","4"}}), b=matrix(new String[][]{{"5","6"},{"7","8"}});
        equal(a.add(b).get(1,1),"12"); equal(a.subtract(b).get(0,0),"-4");
        equal(a.multiply(b).get(0,0),"19"); equal(a.multiply(b).get(1,1),"50");
        equal(a.determinant(),"-2"); equal(b.determinant(),"-2");
        equal(matrix(new String[][]{{"0","1"},{"2","3"}}).determinant(),"-2");
        equal(matrix(new String[][]{{"1.5","2"},{"3","4.2"}}).determinant(),"0.3");
        equal(matrix(new String[][]{{"0.001"}}).determinant(),"0.001");
        equal(matrix(new String[][]{{"1","2"},{"2","4"}}).determinant(),"0");
        Matrix rect=matrix(new String[][]{{"1","2","3"}});
        try { rect.determinant(); throw new AssertionError("Ожидался отказ для неквадратной матрицы"); } catch (IllegalArgumentException expected) { }
        try { a.add(rect); throw new AssertionError("Ожидался отказ для разных размеров"); } catch (IllegalArgumentException expected) { }
        try { rect.multiply(rect); throw new AssertionError("Ожидался отказ при умножении"); } catch (IllegalArgumentException expected) { }
        Random random=new Random(19026);
        for(int n=1;n<=5;n++) for(int iteration=0;iteration<60;iteration++) {
            int[][] ints=new int[n][n]; String[][] values=new String[n][n];
            for(int i=0;i<n;i++) for(int j=0;j<n;j++) { ints[i][j]=random.nextInt(9)-4; values[i][j]=Integer.toString(ints[i][j]); }
            equal(matrix(values).determinant(),reference(ints).toString());
        }
        Path file=Files.createTempFile("matrix-", ".txt");
        try {
            Files.writeString(file,"1,5 2\n3 4,2\n",StandardCharsets.UTF_8); equal(Matrix.read(file).determinant(),"0.3");
            Files.writeString(file,"1 2\n3\n",StandardCharsets.UTF_8);
            try { Matrix.read(file); throw new AssertionError("Ожидался отказ для неровных строк"); } catch(java.io.IOException expected) { }
        } finally { Files.deleteIfExists(file); }
        System.out.println("Проверки пройдены: операции, ограничения, файлы и 300 определителей.");
    }
}
