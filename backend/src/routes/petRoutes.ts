import { Router } from 'express';
import { authenticate } from '../middleware/auth';
import * as petController from '../controllers/petController';

const router = Router();

// Public routes
router.get('/pet-types', petController.getPetTypes);
router.get('/pet-breeds', petController.getPetBreeds);

// Protected routes - Customer
router.get('/pets/my', authenticate, petController.getMyPets);
router.post('/pets', authenticate, petController.createPet);

// Protected routes - Admin
router.get('/pets', authenticate, petController.getPets);
router.get('/pets/:id', authenticate, petController.getPetById);
router.put('/pets/:id', authenticate, petController.updatePet);
router.delete('/pets/:id', authenticate, petController.deletePet);

// Medical Records
router.get('/pet-medical-records', authenticate, petController.getMedicalRecords);
router.post('/pet-medical-records', authenticate, petController.createMedicalRecord);

// Vaccinations
router.get('/vaccinations', authenticate, petController.getVaccinations);
router.post('/vaccinations', authenticate, petController.createVaccination);
router.put('/vaccinations/:id', authenticate, petController.updateVaccination);
router.delete('/vaccinations/:id', authenticate, petController.deleteVaccination);

export default router;
