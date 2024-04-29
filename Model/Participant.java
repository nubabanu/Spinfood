public class Participant {
    private String id;
    private String name;
    private FoodPreference foodPreference;
    private int age;
    private Gender gender;
    private HasKitchen hasKitchen;
    private String kitchenStory;
    private double kitchenLongitude;
    private double kitchenLatitude;

    public Participant(String id, String name, FoodPreference foodPreference, int age, Gender gender, HasKitchen hasKitchen, String kitchenStory, double kitchenLongitude, double kitchenLatitude) {
        this.id = id;
        this.name = name;
        this.foodPreference = foodPreference;
        this.age = age;
        this.gender = gender;
        this.hasKitchen = hasKitchen;
        this.kitchenStory = kitchenStory;
        this.kitchenLongitude = kitchenLongitude;
        this.kitchenLatitude = kitchenLatitude;
    }

    public double getKitchenLatitude() {
        return kitchenLatitude;
    }

    public void setKitchenLatitude(double kitchenLatitude) {
        this.kitchenLatitude = kitchenLatitude;
    }

    public String getKitchenStory() {
        return kitchenStory;
    }

    public void setKitchenStory(String kitchenStory) {
        this.kitchenStory = kitchenStory;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public FoodPreference getFoodPreference() {
        return foodPreference;
    }

    public void setFoodPreference(FoodPreference foodPreference) {
        this.foodPreference = foodPreference;
    }

    public HasKitchen isHasKitchen() {
        return hasKitchen;
    }

    public void setHasKitchen(HasKitchen hasKitchen) {
        this.hasKitchen = hasKitchen;
    }

    public double getKitchenLongitude() {
        return kitchenLongitude;
    }

    public void setKitchenLongitude(double kitchenLongitude) {
        this.kitchenLongitude = kitchenLongitude;
    }



}
