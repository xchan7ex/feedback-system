"use client";

import { useEffect, useState } from "react";
import { useParams } from "next/navigation";

type FeedbackViewDto = {
  id: string;
  enterpriseId: string;
  status: "PENDING" | "RESPONDED" | "EXPIRED";
  config: {
    headerText: string;
    headerDescription: string;
    footerText: string;
    ratingLabels: string[];
    thankYouText: string;
    invalidReplyText: string;
    expiredReplyText: string;
  } | null;
};

export default function PublicFeedbackPage() {
  const params = useParams();
  const feedbackId = params.feedbackId as string;

  const [feedback, setFeedback] = useState<FeedbackViewDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [submitted, setSubmitted] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [selectedRating, setSelectedRating] = useState<number | null>(null);

  useEffect(() => {
    fetchFeedbackDetails();
  }, [feedbackId]);

  const fetchFeedbackDetails = async () => {
    try {
      const res = await fetch(`\${process.env.NEXT_PUBLIC_API_URL}/public/feedback/\${feedbackId}`);
      if (res.ok) {
        const data = await res.json();
        setFeedback(data);
      } else {
        setError("Feedback request not found or invalid.");
      }
    } catch (err) {
      setError("Failed to load feedback details. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const handleRatingSubmit = async (rating: number) => {
    setSubmitting(true);
    setSelectedRating(rating);
    setError(null);
    try {
      const res = await fetch(`\${process.env.NEXT_PUBLIC_API_URL}/public/feedback/\${feedbackId}/respond`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ rating })
      });
      
      if (res.ok) {
        setSubmitted(true);
      } else {
        const data = await res.json();
        setError(data.error || "Failed to submit rating.");
      }
    } catch (err: any) {
      setError("Network error. Could not submit feedback.");
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) return <div className="min-h-screen flex items-center justify-center bg-gray-50"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div></div>;

  if (error || !feedback) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50 p-4">
        <div className="bg-white p-8 rounded-2xl shadow-lg max-w-md w-full text-center border-t-4 border-red-500">
          <svg className="w-16 h-16 text-red-500 mx-auto mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          <h2 className="text-2xl font-bold text-gray-800 mb-2">Oops!</h2>
          <p className="text-gray-600">{error || "Something went wrong"}</p>
        </div>
      </div>
    );
  }

  const { config, status } = feedback;

  // Fallbacks if config is missing
  const headerText = config?.headerText || "Rate your experience";
  const headerDescription = config?.headerDescription || "We value your feedback.";
  const footerText = config?.footerText || "Thank you";
  const thankYouText = config?.thankYouText || "Thank you for sharing your feedback!";
  const expiredReplyText = config?.expiredReplyText || "Sorry, this feedback link has expired.";
  const invalidReplyText = config?.invalidReplyText || "This feedback has already been submitted.";
  const ratingLabels = config?.ratingLabels || ["1", "2", "3", "4", "5"];

  if (status === "EXPIRED") {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50 p-4">
        <div className="bg-white p-8 rounded-2xl shadow-lg max-w-md w-full text-center border-t-4 border-orange-500">
          <svg className="w-16 h-16 text-orange-500 mx-auto mb-4" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z"></path></svg>
          <h2 className="text-2xl font-bold text-gray-800 mb-2">Expired Form</h2>
          <p className="text-gray-600">{expiredReplyText}</p>
        </div>
      </div>
    );
  }

  if (status === "RESPONDED" || submitted) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50 p-4">
        <div className="bg-white p-8 rounded-2xl shadow-lg max-w-md w-full text-center border-t-4 border-green-500 transform transition-all duration-500 scale-100">
          <div className="mx-auto flex items-center justify-center h-16 w-16 rounded-full bg-green-100 mb-6">
            <svg className="h-8 w-8 text-green-600" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M5 13l4 4L19 7"></path></svg>
          </div>
          <h2 className="text-2xl font-bold text-gray-800 mb-2">Success!</h2>
          <p className="text-gray-600">{submitted ? thankYouText : invalidReplyText}</p>
        </div>
      </div>
    );
  }

  // PENDING state
  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 p-4 font-sans">
      <div className="bg-white p-10 rounded-3xl shadow-xl max-w-md w-full border border-gray-100">
        <div className="text-center mb-10">
          <h1 className="text-2xl font-bold text-gray-900">{headerText}</h1>
          <p className="text-gray-500 mt-3 text-sm">{headerDescription}</p>
        </div>

        <div className="flex justify-between items-center py-6 relative">
          <div className="absolute top-1/2 left-4 right-4 h-1 bg-gray-100 -z-10 -translate-y-1/2"></div>
          {[1, 2, 3, 4, 5].map((rating, idx) => (
            <button
              key={rating}
              onClick={() => handleRatingSubmit(rating)}
              disabled={submitting}
              title={ratingLabels[idx]}
              className={`
                w-12 h-12 rounded-full flex items-center justify-center text-lg font-bold transition-all
                \${submitting && selectedRating === rating ? 'bg-blue-600 text-white scale-110 shadow-lg' : ''}
                \${submitting && selectedRating !== rating ? 'bg-white text-gray-300 border border-gray-200 cursor-not-allowed hidden md:block' : ''}
                \${!submitting ? 'bg-white border-2 border-gray-200 text-gray-600 hover:border-blue-500 hover:text-blue-600 hover:shadow-md hover:-translate-y-1' : ''}
              `}
            >
              {submitting && selectedRating === rating ? (
                <svg className="animate-spin h-5 w-5 text-white" viewBox="0 0 24 24">
                  <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" fill="none"></circle>
                  <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                </svg>
              ) : (
                rating
              )}
            </button>
          ))}
        </div>
        
        <div className="flex justify-between text-xs font-medium text-gray-400 mt-2 px-1">
          <span>{ratingLabels[0]}</span>
          <span>{ratingLabels[4]}</span>
        </div>

        <div className="text-center mt-12 pt-6 border-t border-gray-50">
          <p className="text-xs text-gray-400 font-medium">{footerText}</p>
        </div>
      </div>
    </div>
  );
}
