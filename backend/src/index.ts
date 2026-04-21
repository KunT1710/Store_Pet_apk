import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import connectDB from './config/database';
import authRoutes from './routes/authRoutes';
import { errorHandler } from './middleware/errorHandler';

// Load biến môi trường
dotenv.config();

const app = express();
const PORT = process.env.PORT || 5000;

// Middleware

app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// ============================
// Routes
// ============================
app.get('/api', (_req, res) => {
  res.json({
    message: 'Store Pet API is running 🐾',
    version: '1.0.0',
  });
});

app.use('/api/auth', authRoutes);

// ============================
// Error Handler (phải đặt cuối cùng)
// ============================
app.use(errorHandler);

// ============================
// Start Server
// ============================
const startServer = async () => {
  await connectDB();

  app.listen(PORT, () => {
    console.log(`🐾 Store Pet API running on http://localhost:${PORT}`);
    console.log(`📋 Health check: http://localhost:${PORT}/api`);
  });
};

startServer();

export default app;
