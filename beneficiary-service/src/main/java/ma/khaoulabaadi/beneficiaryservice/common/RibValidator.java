package ma.khaoulabaadi.beneficiaryservice.common;

import java.math.BigInteger;

/**
 * Simulation du service REST externe de validation de RIB (POC).
 * RIB marocain = 24 chiffres : code banque (3) + code ville (3) + n° de compte (16) + clé (2).
 * Clé = 97 - ((89*banque + 15*ville + 3*compte) mod 97)
 */
public final class RibValidator {

    private RibValidator() {
    }

    public static boolean isValid(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) {
            return false;
        }
        BigInteger bank = new BigInteger(rib.substring(0, 3));
        BigInteger city = new BigInteger(rib.substring(3, 6));
        BigInteger account = new BigInteger(rib.substring(6, 22));
        int key = Integer.parseInt(rib.substring(22, 24));

        BigInteger sum = bank.multiply(BigInteger.valueOf(89))
                .add(city.multiply(BigInteger.valueOf(15)))
                .add(account.multiply(BigInteger.valueOf(3)));
        int expected = 97 - sum.mod(BigInteger.valueOf(97)).intValue();
        return expected == key;
    }
}
