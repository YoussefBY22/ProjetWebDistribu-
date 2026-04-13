import { Hall } from '../model/hall.model';
import { Reservation } from '../model/reservation.model';
import { User } from '../model/user.model';

export const MOCK_USERS: User[] = [
  {
    id: 1,
    firstName: 'Admin',
    lastName: 'OnFaitOu',
    email: 'admin@onfaitou.com',
    phone: '+216 20 000 000',
    password: 'Admin123!',
    createdAt: '2026-01-10T10:00:00.000Z'
  },
  {
    id: 2,
    firstName: 'Sarah',
    lastName: 'Ben Ali',
    email: 'sarah@onfaitou.com',
    phone: '+216 21 111 222',
    password: 'Sarah123!',
    createdAt: '2026-02-15T09:20:00.000Z'
  },
  {
    id: 3,
    firstName: 'Demo',
    lastName: 'User',
    email: 'demo@onfaitou.com',
    phone: '+216 22 333 444',
    password: 'demo123',
    createdAt: '2026-04-09T10:00:00.000Z'
  }
];

export const MOCK_HALLS: Hall[] = [
  {
    id: 1,
    name: 'Royal Palace Hall',
    city: 'Tunis',
    type: 'Wedding',
    capacity: 450,
    pricePerDay: 3200,
    imageUrl: 'assets/img/gallery/gallery-01.jpg',
    amenities: ['Parking', 'Catering Area', 'VIP Lounge', 'Sound System'],
    description: 'A premium venue designed for elegant weddings and large private celebrations.'
  },
  {
    id: 2,
    name: 'Business Convention Center',
    city: 'Sfax',
    type: 'Conference',
    capacity: 300,
    pricePerDay: 2800,
    imageUrl: 'assets/img/gallery/gallery-02.jpg',
    amenities: ['Projectors', 'Stage', 'High-Speed Wi-Fi', 'Translation Booth'],
    description: 'Modern infrastructure for conferences, seminars, and corporate gatherings.'
  },
  {
    id: 3,
    name: 'Sunset Garden Venue',
    city: 'Sousse',
    type: 'Birthday',
    capacity: 180,
    pricePerDay: 1800,
    imageUrl: 'assets/img/gallery/gallery-03.jpg',
    amenities: ['Outdoor Space', 'Kids Zone', 'Live Music Setup'],
    description: 'A warm and vibrant space for birthdays and intimate private events.'
  },
  {
    id: 4,
    name: 'Elite Seminar Hall',
    city: 'Nabeul',
    type: 'Seminar',
    capacity: 220,
    pricePerDay: 2100,
    imageUrl: 'assets/img/gallery/gallery-04.jpg',
    amenities: ['Modular Seating', 'Video Wall', 'Coffee Corner'],
    description: 'An adaptable seminar hall for workshops, training sessions, and networking events.'
  }
];

export const MOCK_RESERVATIONS: Reservation[] = [
  {
    id: 1,
    userId: 2,
    hallId: 1,
    eventType: 'Wedding',
    eventDate: '2026-09-12',
    guests: 250,
    status: 'confirmed',
    totalAmount: 3200,
    createdAt: '2026-03-20T11:40:00.000Z'
  }
];
