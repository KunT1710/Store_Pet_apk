import { Router } from 'express';
import { authenticate, authorize } from '../middleware/auth';
import * as appointmentController from '../controllers/appointmentController';

const router = Router();

// Static routes MUST come before parameterized routes (:id)
// Public routes
router.get('/appointments/available-slots', appointmentController.getAvailableSlots);

// Customer routes
router.get('/appointments/my', authenticate, appointmentController.getMyAppointments);

// Today count - must be before /:id
router.get('/appointments/today/count', authenticate, appointmentController.getTodayAppointmentsCount);

// Staff appointments - must be before /:id
router.get('/appointments/staff/:staffId', authenticate, appointmentController.getStaffAppointments);

// Admin/Staff routes
router.get('/appointments', authenticate, appointmentController.getAppointments);
router.post('/appointments', authenticate, appointmentController.createAppointment);

// Parameterized routes - AFTER static routes
router.get('/appointments/:id', authenticate, appointmentController.getAppointmentById);
router.put('/appointments/:id', authenticate, appointmentController.updateAppointment);
router.put('/appointments/:id/status', authenticate, authorize('admin', 'staff'), appointmentController.updateAppointmentStatus);
router.put('/appointments/:id/cancel', authenticate, appointmentController.cancelAppointment);

// Appointment services
router.get('/appointments/:id/services', authenticate, appointmentController.getAppointmentServices);
router.post('/appointments/:id/services', authenticate, appointmentController.addServiceToAppointment);

export default router;
