



// import org.json.JSONObject;
// import java.math.BigInteger;
// import java.nio.file.Files;
// import java.nio.file.Paths;
// import java.util.ArrayList;
// import java.util.List;

// class BigFraction {
//     BigInteger num, den; // numerator, denominator

//     BigFraction(BigInteger num, BigInteger den) {
//         if (den.signum() == 0) throw new ArithmeticException("Divide by zero");
//         if (den.signum() < 0) { num = num.negate(); den = den.negate(); }
//         BigInteger g = num.gcd(den);
//         this.num = num.divide(g);
//         this.den = den.divide(g);
//     }

//     BigFraction(long n) { this(BigInteger.valueOf(n), BigInteger.ONE); }

//     BigFraction add(BigFraction o) {
//         return new BigFraction(
//             this.num.multiply(o.den).add(o.num.multiply(this.den)),
//             this.den.multiply(o.den)
//         );
//     }

//     BigFraction subtract(BigFraction o) {
//         return new BigFraction(
//             this.num.multiply(o.den).subtract(o.num.multiply(this.den)),
//             this.den.multiply(o.den)
//         );
//     }

//     BigFraction multiply(BigFraction o) {
//         return new BigFraction(this.num.multiply(o.num), this.den.multiply(o.den));
//     }

//     BigFraction divide(BigFraction o) {
//         return new BigFraction(this.num.multiply(o.den), this.den.multiply(o.num));
//     }
// }

// public class FindConstants {

//     static BigInteger decodeY(String baseStr, String valueStr) {
//         int base = Integer.parseInt(baseStr);
//         return new BigInteger(valueStr, base);
//     }

//     public static void main(String[] args) throws Exception {
//         // Read JSON file
//         String content = new String(Files.readAllBytes(Paths.get("input.json")));
//         JSONObject json = new JSONObject(content);

//         // Extract n & k
//         JSONObject keys = json.getJSONObject("keys");
//         int k = keys.getInt("k");

//         // Store points
//         List<BigInteger> xs = new ArrayList<>();
//         List<BigInteger> ys = new ArrayList<>();

//         for (String key : json.keySet()) {
//             if (key.equals("keys")) continue;
//             BigInteger x = new BigInteger(key);
//             JSONObject point = json.getJSONObject(key);
//             BigInteger y = decodeY(point.getString("base"), point.getString("value"));
//             xs.add(x);
//             ys.add(y);
//             if (xs.size() == k) break; // only need k points
//         }

//         // Matrix for Gaussian elimination (k x (k+1))
//         BigFraction[][] mat = new BigFraction[k][k + 1];
//         for (int i = 0; i < k; i++) {
//             for (int j = 0; j < k; j++) {
//                 mat[i][j] = new BigFraction(xs.get(i).pow(k - j - 1), BigInteger.ONE);
//             }
//             mat[i][k] = new BigFraction(ys.get(i), BigInteger.ONE);
//         }

//         // Gaussian elimination
//         for (int i = 0; i < k; i++) {
//             // Normalize pivot row
//             BigFraction pivot = mat[i][i];
//             for (int j = 0; j <= k; j++) mat[i][j] = mat[i][j].divide(pivot);

//             // Eliminate other rows
//             for (int r = 0; r < k; r++) {
//                 if (r != i) {
//                     BigFraction factor = mat[r][i];
//                     for (int c = 0; c <= k; c++) {
//                         mat[r][c] = mat[r][c].subtract(factor.multiply(mat[i][c]));
//                     }
//                 }
//             }
//         }

//         // Constant term is last coefficient (mat[k-1][k])
//         BigInteger constant = mat[k - 1][k].num.divide(mat[k - 1][k].den);
//         System.out.println(constant);
//     }
// }



import org.json.JSONObject;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

class BigFraction {
    BigInteger num, den;

    BigFraction(BigInteger num, BigInteger den) {
        if (den.signum() == 0) throw new ArithmeticException("Divide by zero");
        if (den.signum() < 0) { num = num.negate(); den = den.negate(); }
        BigInteger g = num.gcd(den);
        this.num = num.divide(g);
        this.den = den.divide(g);
    }

    BigFraction(long n) { this(BigInteger.valueOf(n), BigInteger.ONE); }

    BigFraction add(BigFraction o) {
        return new BigFraction(
            this.num.multiply(o.den).add(o.num.multiply(this.den)),
            this.den.multiply(o.den)
        );
    }

    BigFraction subtract(BigFraction o) {
        return new BigFraction(
            this.num.multiply(o.den).subtract(o.num.multiply(this.den)),
            this.den.multiply(o.den)
        );
    }

    BigFraction multiply(BigFraction o) {
        return new BigFraction(this.num.multiply(o.num), this.den.multiply(o.den));
    }

    BigFraction divide(BigFraction o) {
        return new BigFraction(this.num.multiply(o.den), this.den.multiply(o.num));
    }
}

public class FindConstants {

    static BigInteger decodeY(String baseStr, String valueStr) {
        int base = Integer.parseInt(baseStr);
        return new BigInteger(valueStr, base);
    }

    public static void main(String[] args) throws Exception {
        String content = new String(Files.readAllBytes(Paths.get("input.json")));
        JSONObject json = new JSONObject(content);
        JSONObject keys = json.getJSONObject("keys");
        int k = keys.getInt("k");

        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String key : json.keySet()) {
            if (key.equals("keys")) continue;
            BigInteger x = new BigInteger(key);
            JSONObject point = json.getJSONObject(key);
            BigInteger y = decodeY(point.getString("base"), point.getString("value"));
            xs.add(x);
            ys.add(y);
            if (xs.size() == k) break;
        }

        BigFraction[][] mat = new BigFraction[k][k + 1];
        for (int i = 0; i < k; i++) {
            for (int j = 0; j < k; j++) {
                mat[i][j] = new BigFraction(xs.get(i).pow(k - j - 1), BigInteger.ONE);
            }
            mat[i][k] = new BigFraction(ys.get(i), BigInteger.ONE);
        }

        for (int i = 0; i < k; i++) {
            BigFraction pivot = mat[i][i];
            for (int j = 0; j <= k; j++) mat[i][j] = mat[i][j].divide(pivot);
            for (int r = 0; r < k; r++) {
                if (r != i) {
                    BigFraction factor = mat[r][i];
                    for (int c = 0; c <= k; c++) {
                        mat[r][c] = mat[r][c].subtract(factor.multiply(mat[i][c]));
                    }
                }
            }
        }

        BigInteger constant = mat[k - 1][k].num.divide(mat[k - 1][k].den);
        System.out.println(constant);
    }
}
