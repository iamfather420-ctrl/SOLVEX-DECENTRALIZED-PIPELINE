/**
 * ==============================================================================
 * CLAIM OF INTELLECTUAL PROPERTY & ORIGINAL PROVENANCE
 * AUTHOR / TRUSTEE: TODD JEFFREY ITES JR. (TJ)
 * PROJECT ANCHOR: SOLVEX DECENTRALIZED PIPELINE CAAS
 *
 * GENESIS ENTRY TIMESTAMP: DECEMBER 25, 2025
 * SECURITY PERIMETER CONSTRAINT: 380-CHARACTER CRYPTOGRAPHIC HEADER REQUIRED
 * HARDWARE ROOT VALIDATION SIGNATURE: MAESTRO_AGE_2026
 *
 * NOTICE: THIS SOFTWARE IS AN INDEPENDENT SCRIPTURAL AND CRYPTOGRAPHIC BUILD.
 * ANY UNAUTHORIZED REPLICATION, REVERSE-ENGINEERING, OR SYSTEMIC TRESPASS 
 * CONSTITUTES AN IMMEDIATE INFRINGEMENT OF ORIGINAL PROVENANCE.
 * ==============================================================================
 */

/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useState } from 'react';
import { motion } from 'motion/react';
import SolveXDashboard from './components/SolveXDashboard';
import RoleSelection from './components/RoleSelection';

const solvexLogoSvg = `<svg xmlns='http://www.w3.org/2000/svg' width='400' height='150' viewBox='0 0 400 150'>
  <text x='40' y='90' fill='white' font-family='system-ui, -apple-system, sans-serif' font-weight='900' font-size='60' letter-spacing='5'>SOLVE</text>
  <path d='M 275 42 L 288 42 L 320 90 L 307 90 Z' fill='white'/>
  <path d='M 255 90 L 270 90 Q 300 65 375 25 Q 285 60 255 90 Z' fill='white'/>
</svg>`;

export default function App() {
  const [role, setRole] = useState<string | null>(null);

  return (
    <div className="min-h-screen bg-obsidian flex items-center justify-center relative overflow-hidden">
      {/* SolveX SpaceX-styled Pattern Background */}
      <div className="absolute inset-0 z-0 pointer-events-none overflow-hidden bg-obsidian">
        {/* Subtle Radial Pulse */}
        <motion.div 
          animate={{ backgroundPosition: ['0% 0%', '100% 100%'] }}
          transition={{ duration: 25, repeat: Infinity, repeatType: 'reverse', ease: 'linear' }}
          className="absolute inset-0 bg-[radial-gradient(ellipse_at_center,_var(--tw-gradient-stops))] from-white/5 via-[#09090b] to-[#000000] bg-[length:200%_200%] z-0"
        />
        
        {/* Tiled Endless Logo Grid */}
        <motion.div
           animate={{ backgroundPosition: ['0px 0px', '400px 150px'] }}
           transition={{ duration: 15, repeat: Infinity, ease: 'linear' }}
           className="absolute inset-[-50%] w-[200%] h-[200%] opacity-20 z-10"
           style={{
             backgroundImage: `url("data:image/svg+xml;utf8,${encodeURIComponent(solvexLogoSvg)}")`,
             backgroundSize: "400px 150px",
             backgroundRepeat: "repeat",
             transform: "rotate(-15deg)"
           }}
        />

        {/* Depth Gradients to blend edges */}
        <div className="absolute inset-0 bg-gradient-to-t from-obsidian via-transparent to-obsidian opacity-90 z-20" />
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_center,transparent_40%,var(--color-obsidian)_100%)] z-30" />
      </div>

      <div className="relative z-40 w-full h-full flex items-center justify-center">
        {!role ? <RoleSelection onSelect={setRole} /> : <SolveXDashboard role={role} onBack={() => setRole(null)} />}
      </div>
    </div>
  );
}
