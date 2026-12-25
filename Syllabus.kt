package com.study.lock

val syllabus = mapOf(
"Physics" to "Electric Charges and Fields|Electrostatic Potential and Capacitance|Current Electricity|Moving Charges and Magnetism|Magnetism and Matter|Electromagnetic Induction|Alternating Current|Electromagnetic Waves|Ray Optics|Wave Optics|Dual Nature of Radiation and Matter|Atoms|Nuclei|Semiconductor Electronics",
"Chemistry" to "Solutions|Electrochemistry|Chemical Kinetics|d and f Block Elements|Coordination Compounds|Haloalkanes and Haloarenes|Alcohols, Phenols and Ethers|Aldehydes, Ketones and Carboxylic Acids|Amines|Biomolecules",
"Maths" to "Relations and Functions|Inverse Trigonometric Functions|Matrices|Determinants|Continuity and Differentiability|Application of Derivatives|Integrals|Application of Integrals|Differential Equations|Vector Algebra|Three Dimensional Geometry|Linear Programming|Probability",
"Biology" to "Sexual Reproduction in Flowering Plants|Human Reproduction|Reproductive Health|Principles of Inheritance and Variation|Molecular Basis of Inheritance|Evolution|Human Health and Disease|Microbes in Human Welfare|Biotechnology: Principles and Processes|Biotechnology and its Applications|Organisms and Populations|Ecosystem|Biodiversity and Conservation"
).mapValues { it.value.split("|") }
