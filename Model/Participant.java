
/**
 * Represents a participant with various attributes such as
 * name the name of the participant
 * foodPreference the food preference of the participant
 * age the age of the participant
 * gender the gender of the participant
 * kitchenExists whether the participant has a kitchen available
 * kitchenStory the floor of the kitchen, if available
 * kitchenLongitude the longitude coordinate of the kitchen location, if available
 * kitchenLatitude the latitude coordinate of the kitchen location, if available
 */
public class Participant {
    private String id;
    private String name;
    private FoodPreference foodPreference;
    private Integer age;
    private Gender gender;

    //Klasse "Kitchen" erstellen?
    private KitchenExists kitchenExists;
    private Integer kitchenStory;
    private Double kitchenLongitude; //Klasse "Location" erstellen?
    private Double kitchenLatitude;


    public Participant(String id, String name, FoodPreference foodPreference, Integer age, Gender gender,
                       KitchenExists kitchenExists, Integer kitchenStory, Double kitchenLongitude, Double kitchenLatitude) {
        this.id = id;
        this.name = name;
        this.foodPreference = foodPreference;
        this.age = age;
        this.gender = gender;
        this.kitchenExists = kitchenExists;
        this.kitchenStory = kitchenStory;
        this.kitchenLongitude = kitchenLongitude;
        this.kitchenLatitude = kitchenLatitude;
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

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public KitchenExists getKitchenExists() {
        return kitchenExists;
    }

    public void setKitchenExists(KitchenExists kitchenExists) {
        this.kitchenExists = kitchenExists;
    }

    public Integer getKitchenStory() {
        return kitchenStory;
    }

    public void setKitchenStory(Integer kitchenStory) {
        this.kitchenStory = kitchenStory;
    }

    public Double getKitchenLongitude() {
        return kitchenLongitude;
    }

    public void setKitchenLongitude(Double kitchenLongitude) {
        this.kitchenLongitude = kitchenLongitude;
    }

    public Double getKitchenLatitude() {
        return kitchenLatitude;
    }

    public void setKitchenLatitude(Double kitchenLatitude) {
        this.kitchenLatitude = kitchenLatitude;
    }


}
