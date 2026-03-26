"use client";

import { useEffect, useState } from "react";
import { useParams } from "next/navigation";

type FeedbackFormConfig = {
  headerText: string;
  headerDescription: string;
  footerText: string;
  ratingLabels: string[];
  thankYouText: string;
  invalidReplyText: string;
  expiredReplyText: string;
  skipForChannels: string[];
};

export default function AdminFeedbackForm() {
  const params = useParams();
  const enterpriseId = params.enterpriseId as string;

  const [config, setConfig] = useState<FeedbackFormConfig | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);

  useEffect(() => {
    fetchConfig();
  }, [enterpriseId]);

  const fetchConfig = async () => {
    try {
      const res = await fetch(`\${process.env.NEXT_PUBLIC_API_URL}/admin/enterprises/\${enterpriseId}/session-feedback-form`);
      if (res.ok) {
        const data = await res.json();
        setConfig(data);
      } else {
        // Fallback default config if not found
        setConfig({
          headerText: "Rate our Service",
          headerDescription: "Your feedback helps us improve.",
          footerText: "Thank you",
          ratingLabels: ["1", "2", "3", "4", "5"],
          thankYouText: "Thanks!",
          invalidReplyText: "Invalid",
          expiredReplyText: "Expired",
          skipForChannels: []
        });
      }
    } catch (err: any) {
      setError(err.message || "Failed to fetch config");
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (field: keyof FeedbackFormConfig, value: any) => {
    if (config) {
      setConfig({ ...config, [field]: value });
    }
  };

  const handleRatingLabelChange = (index: number, value: string) => {
    if (config) {
      const newLabels = [...config.ratingLabels];
      newLabels[index] = value;
      setConfig({ ...config, ratingLabels: newLabels });
    }
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!config) return;
    setError(null);
    setSuccess(false);

    try {
      const res = await fetch(`\${process.env.NEXT_PUBLIC_API_URL}/admin/enterprises/\${enterpriseId}/session-feedback-form`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(config)
      });
      
      const data = await res.json();
      if (!res.ok) {
        throw new Error(data.error || "Failed to save configuration");
      }
      setSuccess(true);
      setTimeout(() => setSuccess(false), 3000);
    } catch (err: any) {
      setError(err.message);
    }
  };

  if (loading) return <div className="p-8">Loading configuration...</div>;
  if (!config) return <div className="p-8 text-red-500">Error loading configuration</div>;

  return (
    <div className="min-h-screen bg-gray-50 flex flex-col md:flex-row gap-8 p-8">
      {/* Editor Column */}
      <div className="w-full md:w-1/2 bg-white rounded-xl shadow p-6">
        <h1 className="text-2xl font-bold mb-6 text-gray-800">Edit Feedback Form ({enterpriseId})</h1>
        
        {error && <div className="bg-red-100 text-red-700 p-3 rounded mb-4">{error}</div>}
        {success && <div className="bg-green-100 text-green-700 p-3 rounded mb-4">Saved successfully!</div>}

        <form onSubmit={handleSave} className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-1">Header Text</label>
            <input 
              type="text" 
              value={config.headerText} 
              onChange={(e) => handleChange("headerText", e.target.value)}
              className="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500"
              required 
            />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Header Description</label>
            <textarea 
              value={config.headerDescription} 
              onChange={(e) => handleChange("headerDescription", e.target.value)}
              className="w-full border p-2 rounded focus:ring-2 focus:ring-blue-500"
              required 
            />
          </div>

          <div className="border-t pt-4">
            <label className="block text-sm font-medium mb-2">Rating Labels (1 to 5)</label>
            {config.ratingLabels.map((lbl, idx) => (
              <div key={idx} className="flex items-center gap-2 mb-2">
                <span className="w-8 text-center bg-gray-100 rounded p-1">{idx + 1}</span>
                <input 
                  type="text" 
                  value={lbl} 
                  onChange={(e) => handleRatingLabelChange(idx, e.target.value)}
                  className="flex-1 border p-2 rounded"
                  required 
                />
              </div>
            ))}
          </div>

          <div className="border-t pt-4 grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium mb-1">Thank You Text</label>
              <input 
                type="text" 
                value={config.thankYouText} 
                onChange={(e) => handleChange("thankYouText", e.target.value)}
                className="w-full border p-2 rounded"
                required 
              />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">Footer Text</label>
              <input 
                type="text" 
                value={config.footerText} 
                onChange={(e) => handleChange("footerText", e.target.value)}
                className="w-full border p-2 rounded"
                required 
              />
            </div>
          </div>

          <div className="border-t pt-4 grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium mb-1">Invalid Reply Text</label>
              <input 
                type="text" 
                value={config.invalidReplyText} 
                onChange={(e) => handleChange("invalidReplyText", e.target.value)}
                className="w-full border p-2 rounded"
                required 
              />
            </div>
            <div>
              <label className="block text-sm font-medium mb-1">Expired Reply Text</label>
              <input 
                type="text" 
                value={config.expiredReplyText} 
                onChange={(e) => handleChange("expiredReplyText", e.target.value)}
                className="w-full border p-2 rounded"
                required 
              />
            </div>
          </div>

          <div className="pt-4">
            <button type="submit" className="w-full bg-blue-600 hover:bg-blue-700 text-white font-bold py-3 px-4 rounded transition-colors">
              Save Configuration
            </button>
          </div>
        </form>
      </div>

      {/* Preview Column */}
      <div className="w-full md:w-1/2 flex items-center justify-center p-6 border-l border-gray-200">
        <div className="w-full max-w-sm bg-white border border-gray-200 shadow-xl rounded-3xl overflow-hidden relative">
          <div className="bg-gray-100 h-12 flex items-center justify-center border-b">
            <span className="text-sm font-semibold text-gray-500">Live Preview</span>
          </div>
          
          <div className="p-8 space-y-6">
            <div className="text-center">
              <h2 className="text-xl font-bold text-gray-900">{config.headerText}</h2>
              <p className="text-gray-500 mt-2 text-sm">{config.headerDescription}</p>
            </div>

            <div className="flex justify-between items-center py-4 relative">
              <div className="absolute top-1/2 left-4 right-4 h-1 bg-gray-200 -z-10 -translate-y-1/2"></div>
              {config.ratingLabels.map((_, idx) => (
                <button
                  key={idx}
                  className="w-10 h-10 rounded-full flex items-center justify-center bg-white border-2 border-gray-300 text-gray-600 font-bold hover:border-blue-500 hover:text-blue-500 hover:bg-blue-50 transition-all"
                  title={config.ratingLabels[idx]}
                >
                  {idx + 1}
                </button>
              ))}
            </div>
            <div className="flex justify-between text-xs text-gray-400 px-1">
              <span>{config.ratingLabels[0]}</span>
              <span>{config.ratingLabels[4]}</span>
            </div>

            <div className="text-center pt-8 border-t border-gray-100">
              <p className="text-xs text-gray-400">{config.footerText}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
