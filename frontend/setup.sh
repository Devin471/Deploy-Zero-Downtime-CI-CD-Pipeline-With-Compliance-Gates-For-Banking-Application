#!/bin/bash

# NovaPay Frontend Setup Script
set -e

echo "Installing NovaPay Frontend dependencies..."
npm install --legacy-peer-deps

echo "Frontend setup completed successfully!"
echo ""
echo "To start the development server, run:"
echo "  npm start"
echo ""
echo "The application will be available at http://localhost:3000"
