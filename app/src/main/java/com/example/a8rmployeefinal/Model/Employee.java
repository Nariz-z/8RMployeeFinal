package com.example.a8rmployeefinal.Model;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

// @Entity marks this class as a database table.
@Entity(tableName = "employee_table")
public class Employee implements Parcelable {

    // @PrimaryKey tells Room this is the unique ID for each row.
    // autoGenerate = true means Room will handle creating new IDs.
    @PrimaryKey(autoGenerate = true)
    private int id; // Changed to int for auto-generation

    // --- Field Definitions with GSON and Room annotations ---
    // NOTE: For Room, it's better to have separate first and last names.

    @SerializedName("first_name") // Back to original for getEmployees() compatibility
    private String firstName;

    @SerializedName("last_name") // Back to original for getEmployees() compatibility
    private String lastName;

    @SerializedName("employee_id") // Back to original
    private String employeeId;

    @SerializedName("position")
    private String position;

    @SerializedName("status")
    private String status;

    @SerializedName("address")
    private String address;

    @SerializedName("email")
    private String email;

    @SerializedName("contact_no") // Back to original for getEmployees() compatibility
    private String contact;

    @SerializedName("birth_date") // Back to original
    private String birthDate;

    @SerializedName("date_hired") // Back to original
    private String dateHired;

    @SerializedName("assigned_project") // Back to original
    private String project;

    @SerializedName("daily_rate") // Back to original
    private double dailyRate; // Changed to double for calculations

    // FIXED: Emergency contact fields to match what get_employee.php should return
    @SerializedName("emergency_name")
    private String emergencyName;

    @SerializedName("emergency_contact")
    private String emergencyContact;

    @SerializedName("emergency_address")
    private String emergencyAddress;

    @SerializedName("sss_no") // Back to original
    private String sss;

    @SerializedName("pagibig_no") // Back to original
    private String pagibig;

    @SerializedName("philhealth_no") // Back to original
    private String philhealth;

    // --- Default Constructor for Room ---
    public Employee() {}

    // --- Constructor ---
    // This constructor is now used by Room and your application logic.
    public Employee(String firstName, String lastName, String employeeId, String position, String status, String address, String email, String contact, String birthDate, String dateHired, String project, double dailyRate, String emergencyName, String emergencyContact, String emergencyAddress, String sss, String pagibig, String philhealth) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.employeeId = employeeId;
        this.position = position;
        this.status = status;
        this.address = address;
        this.email = email;
        this.contact = contact;
        this.birthDate = birthDate;
        this.dateHired = dateHired;
        this.project = project;
        this.dailyRate = dailyRate;
        this.emergencyName = emergencyName;
        this.emergencyContact = emergencyContact;
        this.emergencyAddress = emergencyAddress;
        this.sss = sss;
        this.pagibig = pagibig;
        this.philhealth = philhealth;
    }

    // --- Parcelable Implementation ---
    protected Employee(Parcel in) {
        id = in.readInt();
        firstName = in.readString();
        lastName = in.readString();
        employeeId = in.readString();
        position = in.readString();
        status = in.readString();
        address = in.readString();
        email = in.readString();
        contact = in.readString();
        birthDate = in.readString();
        dateHired = in.readString();
        project = in.readString();
        dailyRate = in.readDouble();
        emergencyName = in.readString();
        emergencyContact = in.readString();
        emergencyAddress = in.readString();
        sss = in.readString();
        pagibig = in.readString();
        philhealth = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(firstName);
        dest.writeString(lastName);
        dest.writeString(employeeId);
        dest.writeString(position);
        dest.writeString(status);
        dest.writeString(address);
        dest.writeString(email);
        dest.writeString(contact);
        dest.writeString(birthDate);
        dest.writeString(dateHired);
        dest.writeString(project);
        dest.writeDouble(dailyRate);
        dest.writeString(emergencyName);
        dest.writeString(emergencyContact);
        dest.writeString(emergencyAddress);
        dest.writeString(sss);
        dest.writeString(pagibig);
        dest.writeString(philhealth);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Employee> CREATOR = new Creator<Employee>() {
        @Override
        public Employee createFromParcel(Parcel in) {
            return new Employee(in);
        }

        @Override
        public Employee[] newArray(int size) {
            return new Employee[size];
        }
    };

    // --- Getters and Setters ---
    // Room needs these to interact with the object's fields.
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }
    public String getDateHired() { return dateHired; }
    public void setDateHired(String dateHired) { this.dateHired = dateHired; }
    public String getProject() { return project; }
    public void setProject(String project) { this.project = project; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
    public String getEmergencyName() { return emergencyName; }
    public void setEmergencyName(String emergencyName) { this.emergencyName = emergencyName; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getEmergencyAddress() { return emergencyAddress; }
    public void setEmergencyAddress(String emergencyAddress) { this.emergencyAddress = emergencyAddress; }
    public String getSss() { return sss; }
    public void setSss(String sss) { this.sss = sss; }
    public String getPagibig() { return pagibig; }
    public void setPagibig(String pagibig) { this.pagibig = pagibig; }
    public String getPhilhealth() { return philhealth; }
    public void setPhilhealth(String philhealth) { this.philhealth = philhealth; }
}