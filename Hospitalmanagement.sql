-- Schema setup for HospitalManagement database

CREATE DATABASE IF NOT EXISTS HospitalManagement;
USE HospitalManagement;

CREATE TABLE IF NOT EXISTS patient (
    patient_id INT AUTO_INCREMENT,
    f_name VARCHAR(50) NOT NULL,
    l_name VARCHAR(50) NOT NULL,
    age INT,
    gender VARCHAR(50),
    phone_no BIGINT,
    disease VARCHAR(50),
    PRIMARY KEY (patient_id)
);

CREATE TABLE IF NOT EXISTS doctor (
    doctor_id INT AUTO_INCREMENT,
    f_name VARCHAR(50) NOT NULL,
    l_name VARCHAR(50) NOT NULL,
    specialization VARCHAR(50),
    phone_no BIGINT,
    fees INT,
    PRIMARY KEY (doctor_id)
);

CREATE TABLE IF NOT EXISTS appointment (
    appointment_id INT AUTO_INCREMENT,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'scheduled',
    PRIMARY KEY (appointment_id),
    CONSTRAINT fk_appointment_patient FOREIGN KEY (patient_id) REFERENCES patient (patient_id),
    CONSTRAINT fk_appointment_doctor FOREIGN KEY (doctor_id) REFERENCES doctor (doctor_id)
);
