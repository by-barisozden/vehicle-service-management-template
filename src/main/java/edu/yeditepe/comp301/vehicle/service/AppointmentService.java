package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.exception.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.util.*;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    @Transactional
    public ServiceAppointment createAppointment(AppointmentRequest req) {
        Customer customer = customers.findById(req.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + req.customerId()));
        Vehicle vehicle = vehicles.findById(req.vehicleId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found: " + req.vehicleId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId()))
            throw new BusinessRuleException("Vehicle does not belong to the customer");

        ServiceAppointment appointment =
                new ServiceAppointment(req.appointmentDate(), "SCHEDULED", customer, vehicle);

        BigDecimal total = BigDecimal.ZERO;
        for (AppointmentRequest.ItemRequest item : req.items()) {
            PartsInventoryClient.PartResponse part = inventory.getPart(item.partId());
            PartsInventoryClient.AvailabilityResponse stock =
                    inventory.checkAvailability(item.partId(), item.quantity());
            if (!stock.available())
                throw new InsufficientStockException("Insufficient stock for part " + item.partId());

            appointment.addItem(new AppointmentItem(
                    item.description(), item.partId(), item.quantity(), part.unitPrice()));
            total = total.add(part.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
        }
        appointment.setEstimatedTotal(total);
        return appointments.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment getAppointment(Long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + id));
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }
}