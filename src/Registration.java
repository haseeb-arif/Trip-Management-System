import java.time.LocalDate;

public class Registration {
    private String   regID;
    private String   studentID;
    private String   tripID;
    private boolean  paymentStatus;
    private boolean  consentSigned;
    private String   qrCode;
    private LocalDate registrationDate;
    private float    amountPaid;
    private String   status; // CONFIRMED, CANCELLED, WAITLISTED

    public Registration(String regID, String studentID, String tripID, float amountPaid) {
        this.regID            = regID;
        this.studentID        = studentID;
        this.tripID           = tripID;
        this.paymentStatus    = false;
        this.consentSigned    = false;
        this.registrationDate = LocalDate.now();
        this.amountPaid       = amountPaid;
        this.status           = "WAITLISTED";
        this.qrCode           = "";
    }

    public void processPayment() {
        this.paymentStatus = true;
        this.status        = "CONFIRMED";
        this.qrCode        = "QR-" + regID + "-" + tripID;
    }

    public void generateQR() {
        this.qrCode = "QR-" + regID + "-" + tripID;
    }

    public void cancel() { this.status = "CANCELLED"; }

    // Getters
    public String  getRegID()            { return regID; }
    public String  getStudentID()        { return studentID; }
    public String  getTripID()           { return tripID; }
    public boolean isPaymentStatus()     { return paymentStatus; }
    public boolean isConsentSigned()     { return consentSigned; }
    public String  getQrCode()           { return qrCode; }
    public LocalDate getRegistrationDate(){ return registrationDate; }
    public float   getAmountPaid()       { return amountPaid; }
    public String  getStatus()           { return status; }

    // Setters
    public void setConsentSigned(boolean b) { consentSigned = b; }
    public void setStatus(String s)         { status = s; }
}
