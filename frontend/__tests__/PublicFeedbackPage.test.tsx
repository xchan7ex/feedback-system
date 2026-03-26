import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import PublicFeedbackPage from '../src/app/feedback/[feedbackId]/page';

// Mock useParams
jest.mock('next/navigation', () => ({
  useParams: () => ({ feedbackId: 'req-123' })
}));

describe('PublicFeedbackPage', () => {
  beforeEach(() => {
    // Reset fetch mock
    global.fetch = jest.fn();
  });

  it('renders loading state initially', () => {
    // Pending initial fetch
    (global.fetch as jest.Mock).mockImplementation(() => new Promise(() => {}));
    
    render(<PublicFeedbackPage />);
    expect(document.querySelector('.animate-spin')).toBeInTheDocument();
  });

  it('displays the error state if feedback request is not found', async () => {
    (global.fetch as jest.Mock).mockResolvedValueOnce({
      ok: false,
    });

    render(<PublicFeedbackPage />);

    await waitFor(() => {
      expect(screen.getByText('Feedback request not found or invalid.')).toBeInTheDocument();
    });
  });

  it('displays the feedback form with correct labels when state is PENDING', async () => {
    const mockData = {
      id: "req-123",
      enterpriseId: "ent-1",
      status: "PENDING",
      config: {
        headerText: "Rate Service",
        headerDescription: "Description",
        footerText: "Footer",
        ratingLabels: ["Bad", "Poor", "Okay", "Good", "Great"],
        thankYouText: "Thanks!",
        invalidReplyText: "Invalid",
        expiredReplyText: "Expired",
      }
    };

    (global.fetch as jest.Mock).mockResolvedValueOnce({
      ok: true,
      json: async () => mockData
    });

    render(<PublicFeedbackPage />);

    await waitFor(() => {
      expect(screen.getByText('Rate Service')).toBeInTheDocument();
      expect(screen.getByText('Bad')).toBeInTheDocument(); // First label shown
      expect(screen.getByText('Great')).toBeInTheDocument(); // Last label shown
    });
  });

  it('submits rating and shows success text', async () => {
    const mockData = {
      id: "req-123",
      enterpriseId: "ent-1",
      status: "PENDING",
      config: {
        headerText: "Rate Service",
        headerDescription: "Description",
        footerText: "Footer",
        ratingLabels: ["Bad", "Poor", "Okay", "Good", "Great"],
        thankYouText: "Testing Success",
        invalidReplyText: "Invalid",
        expiredReplyText: "Expired",
      }
    };

    (global.fetch as jest.Mock).mockResolvedValueOnce({
      ok: true,
      json: async () => mockData
    });

    render(<PublicFeedbackPage />);

    // Wait for load
    await waitFor(() => {
      expect(screen.getByText('Rate Service')).toBeInTheDocument();
    });

    // Mock successful submit
    (global.fetch as jest.Mock).mockResolvedValueOnce({
      ok: true,
      json: async () => ({ success: true })
    });

    // Click rating 5 button
    const buttons = screen.getAllByRole('button');
    const button5 = buttons.find(b => b.textContent === '5' || b.title === 'Great');
    if (button5) {
      fireEvent.click(button5);
    }

    await waitFor(() => {
      expect(screen.getByText('Testing Success')).toBeInTheDocument();
      expect(screen.getByText('Success!')).toBeInTheDocument();
    });
  });
});
