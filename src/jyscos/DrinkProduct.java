package jyscos;

/**
 * A drink, such as juice or water. It has a volume in millilitres.
 *
 * Student number: 21327332
 */
public class DrinkProduct extends Product {

    private int volumeMl;

    /**
     * Creates a drink.
     *
     * @param id       unique id
     * @param name     product name
     * @param price    price in pounds
     * @param quantity number in stock
     * @param volumeMl volume of one bottle/can in millilitres (must be above 0)
     * @throws IllegalArgumentException if any value is invalid
     */
    public DrinkProduct(int id, String name, double price, int quantity, int volumeMl) {
        super(id, name, price, quantity);
        setVolumeMl(volumeMl);
    }

    @Override
    public String getType() {
        return Product.DRINK;
    }

    @Override
    public String getExtraDetail() {
        return String.valueOf(volumeMl);
    }

    /** @return the volume in millilitres */
    public int getVolumeMl() {
        return volumeMl;
    }

    /**
     * Sets the volume.
     *
     * @param volumeMl the new volume in millilitres (must be above 0)
     * @throws IllegalArgumentException if the volume is not above 0
     */
    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) {
            throw new IllegalArgumentException("Volume must be greater than zero.");
        }
        this.volumeMl = volumeMl;
    }

    @Override
    public String toString() {
        return super.toString() + " | Volume: " + volumeMl + " ml";
    }
}
