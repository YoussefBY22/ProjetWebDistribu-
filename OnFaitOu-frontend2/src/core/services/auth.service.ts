import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { User } from '../model/user.model';
import { MOCK_USERS } from '../mock/mock-data';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly usersStorageKey = 'onfaitou_users';
  private readonly currentUserStorageKey = 'onfaitou_current_user';
  private readonly currentUserSubject = new BehaviorSubject<User | null>(this.loadCurrentUser());

  currentUser$: Observable<User | null> = this.currentUserSubject.asObservable();

  constructor() {
    this.initializeUsers();
  }

  signUp(payload: Omit<User, 'id' | 'createdAt'>): { success: boolean; message: string } {
    const users = this.getUsers();
    const alreadyExists = users.some(
      (user) => user.email.toLowerCase() === payload.email.trim().toLowerCase()
    );

    if (alreadyExists) {
      return { success: false, message: 'An account with this email already exists.' };
    }

    const newUser: User = {
      ...payload,
      email: payload.email.trim().toLowerCase(),
      id: this.generateUserId(users),
      createdAt: new Date().toISOString()
    };

    users.push(newUser);
    localStorage.setItem(this.usersStorageKey, JSON.stringify(users));

    return { success: true, message: 'Account created successfully. You can now sign in.' };
  }

  signIn(email: string, password: string): { success: boolean; message: string } {
    const users = this.getUsers();
    const normalizedEmail = email.trim().toLowerCase();

    const matchedUser = users.find(
      (user) => user.email.toLowerCase() === normalizedEmail && user.password === password
    );

    if (!matchedUser) {
      return { success: false, message: 'Invalid email or password.' };
    }

    localStorage.setItem(this.currentUserStorageKey, JSON.stringify(matchedUser));
    this.currentUserSubject.next(matchedUser);

    return { success: true, message: 'Welcome back.' };
  }

  logout(): void {
    localStorage.removeItem(this.currentUserStorageKey);
    this.currentUserSubject.next(null);
  }

  isAuthenticated(): boolean {
    return !!this.currentUserSubject.value;
  }

  getCurrentUser(): User | null {
    return this.currentUserSubject.value;
  }

  private initializeUsers(): void {
    const existingRaw = localStorage.getItem(this.usersStorageKey);

    if (!existingRaw) {
      localStorage.setItem(this.usersStorageKey, JSON.stringify(MOCK_USERS));
      return;
    }

    try {
      const existingUsers = JSON.parse(existingRaw) as User[];
      const existingEmails = new Set(existingUsers.map((user) => user.email.toLowerCase()));
      const missingSeedUsers = MOCK_USERS.filter(
        (user) => !existingEmails.has(user.email.toLowerCase())
      );

      if (missingSeedUsers.length) {
        localStorage.setItem(this.usersStorageKey, JSON.stringify([...existingUsers, ...missingSeedUsers]));
      }
    } catch {
      localStorage.setItem(this.usersStorageKey, JSON.stringify(MOCK_USERS));
    }
  }

  private getUsers(): User[] {
    const users = localStorage.getItem(this.usersStorageKey);
    if (!users) {
      return [];
    }

    try {
      return JSON.parse(users) as User[];
    } catch {
      return [];
    }
  }

  private loadCurrentUser(): User | null {
    const value = localStorage.getItem(this.currentUserStorageKey);
    if (!value) {
      return null;
    }

    try {
      return JSON.parse(value) as User;
    } catch {
      return null;
    }
  }

  private generateUserId(users: User[]): number {
    if (!users.length) {
      return 1;
    }

    return Math.max(...users.map((user) => user.id)) + 1;
  }
}
