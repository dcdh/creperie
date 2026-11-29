#!/bin/bash
find src style.css -type f | grep -v '^src/api/' | entr -r sh -c 'npm run dev'
